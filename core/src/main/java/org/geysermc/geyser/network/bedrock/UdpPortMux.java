/*
 * Copyright (c) 2019-2026 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Geyser
 */

package org.geysermc.geyser.network.bedrock;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.DatagramPacket;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.util.concurrent.DefaultThreadFactory;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.configuration.GeyserConfig;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * One public UDP port shared by RakNet and NetherNet (WebRTC / ICE).
 * <p>
 * The public port is owned by this class. Every datagram is classified and relayed to the matching backend,
 * which listens on loopback on the same port number: RakNet on 127.0.0.1, NetherNet ICE on 127.0.0.2.
 * Each remote client gets its own relay socket (with its own loopback source address when the OS allows it),
 * and replies leave through the public socket, so the client always sees the address it sent to.
 * <p>
 * With a wildcard Bedrock address the mux binds every local non-loopback IPv4 address separately, because a
 * wildcard socket would collide with the loopback backends on the same port.
 */
public final class UdpPortMux {
    public static final String RAK_HOST = "127.0.0.1";
    public static final String ICE_HOST = "127.0.0.2";

    private static final int STUN_COOKIE = 0x2112A442;
    private static final long IDLE_NANOS = TimeUnit.SECONDS.toNanos(60);
    /** A session that only ever carried server-list pings is not worth keeping. */
    private static final long PING_IDLE_NANOS = TimeUnit.SECONDS.toNanos(5);
    private static final List<String> STUN_SERVERS = List.of("stun.l.google.com:19302", "stun.cloudflare.com:3478");

    /** Shared mode is automatic when "both" is configured with one port for both; -DgeyserSharedPort=false turns it off. */
    public static boolean enabled(GeyserConfig config) {
        GeyserConfig.BedrockConfig b = config.bedrock();
        int icePort = b.webrtcPort() == 0 ? b.port() : b.webrtcPort();
        return !"false".equalsIgnoreCase(System.getProperty("geyserSharedPort"))
            && b.transport().raknet() && b.transport().nethernet()
            && icePort == b.raknetPort();
    }

    // Flood protection. A session (relay socket) is only created for a packet that opens a handshake, so spoofed
    // random packets cost nothing; per address, packets and new sessions are rate limited, and sessions are capped.
    static final double PACKET_RATE = 6000;
    static final double PACKET_BURST = 12000;
    static final double SESSION_RATE = 10;
    static final int SESSION_BURST = 60;
    static final int MAX_SESSIONS_PER_IP = 64;
    static final int MAX_SESSIONS = 8192;

    private static final byte[] RAK_MAGIC = {0x00, (byte) 0xff, (byte) 0xff, 0x00, (byte) 0xfe, (byte) 0xfe, (byte) 0xfe,
        (byte) 0xfe, (byte) 0xfd, (byte) 0xfd, (byte) 0xfd, (byte) 0xfd, 0x12, 0x34, 0x56, 0x78};

    private record Key(InetSocketAddress client, boolean ice) {}

    private static final class IpState {
        double packets = PACKET_BURST;
        double newSessions = SESSION_BURST;
        long last = System.nanoTime();
        int sessions;
        /** Private/loopback senders: behind Docker or a NAT all players share one such address, so no per-address limits. */
        final boolean trusted;

        IpState(boolean trusted) {
            this.trusted = trusted;
        }

        private void refill(long now) {
            double dt = (now - last) / 1e9;
            packets = Math.min(PACKET_BURST, packets + dt * PACKET_RATE);
            newSessions = Math.min(SESSION_BURST, newSessions + dt * SESSION_RATE);
            last = now;
        }

        synchronized boolean packet(long now) {
            if (trusted) return true;
            refill(now);
            if (packets < 1) return false;
            packets -= 1;
            return true;
        }

        synchronized boolean openSession(long now) {
            if (trusted) {
                sessions++;
                return true;
            }
            refill(now);
            if (newSessions < 1 || sessions >= MAX_SESSIONS_PER_IP) return false;
            newSessions -= 1;
            sessions++;
            return true;
        }

        synchronized void sessionClosed() {
            if (sessions > 0) sessions--;
        }

        synchronized boolean idle(long now) {
            return sessions == 0 && now - last > 120_000_000_000L;
        }
    }

    private static final class Session {
        volatile Channel channel;
        volatile Channel pub;
        final IpState ip;
        volatile long lastUsed = System.nanoTime();
        volatile boolean pingOnly;
        final AtomicInteger in = new AtomicInteger();
        final AtomicInteger out = new AtomicInteger();

        Session(IpState ip) {
            this.ip = ip;
        }
    }

    private static void info(String message) {
        try {
            GeyserImpl geyser = GeyserImpl.getInstance();
            if (geyser != null) geyser.getLogger().info("[UdpMux] " + message);
        } catch (Throwable ignored) {
            // no Geyser around (tests)
        }
    }

    private final java.util.concurrent.atomic.AtomicLong rakIn = new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong iceIn = new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong rakOut = new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong iceOut = new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong droppedUnknown = new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong droppedLimit = new java.util.concurrent.atomic.AtomicLong();
    private volatile String lastStats = "";

    private void reportStats() {
        // RakNet pings from monitors would change the counters all the time: only ICE and drops are worth a line
        String key = "ice=" + iceIn + "/" + iceOut + " dropped=" + droppedUnknown + "/" + droppedLimit;
        if (!key.equals(lastStats)) {
            lastStats = key;
            debug("[UdpMux] " + "in rak=" + rakIn + " ice=" + iceIn + ", out rak=" + rakOut + " ice=" + iceOut
                + ", dropped unknown=" + droppedUnknown + " limit=" + droppedLimit + ", sessions=" + sessions.size());
        }
    }

    private static void debug(String message) {
        try {
            GeyserImpl geyser = GeyserImpl.getInstance();
            if (geyser != null) geyser.getLogger().debug(message);
        } catch (Throwable ignored) {
            // no Geyser around (tests)
        }
    }

    /** A handshake-opening RakNet packet: unconnected ping (0x01/0x02) or open connection request (0x05/0x07). */
    static boolean opensRakNet(ByteBuf b) {
        int ri = b.readerIndex();
        int first = b.getUnsignedByte(ri);
        int off;
        if (first == 0x01 || first == 0x02) off = 9;
        else if (first == 0x05 || first == 0x07) off = 1;
        else return false;
        if (b.readableBytes() < off + RAK_MAGIC.length) return false;
        for (int i = 0; i < RAK_MAGIC.length; i++) {
            if (b.getByte(ri + off + i) != RAK_MAGIC[i]) return false;
        }
        return true;
    }

    /** RakNet unconnected ping (server list). */
    static boolean isPing(ByteBuf b) {
        int first = b.getUnsignedByte(b.readerIndex());
        return first == 0x01 || first == 0x02;
    }

    /** An ICE connectivity check that starts a WebRTC connection: a STUN binding request. */
    static boolean opensIce(ByteBuf b) {
        return b.readableBytes() >= 20 && b.getUnsignedShort(b.readerIndex()) == 0x0001
            && b.getInt(b.readerIndex() + 4) == STUN_COOKIE;
    }

    private final int port;
    private final InetSocketAddress rakTarget;
    private final InetSocketAddress iceTarget;
    private final EventLoopGroup publicGroup = new NioEventLoopGroup(2, new DefaultThreadFactory("UdpMux-public", true));
    private final EventLoopGroup sessionGroup = new NioEventLoopGroup(2, new DefaultThreadFactory("UdpMux-session", true));
    private final Map<Key, Session> sessions = new ConcurrentHashMap<>();
    private final Map<InetAddress, IpState> ipStates = new ConcurrentHashMap<>();
    private final List<Channel> publicChannels = new ArrayList<>();
    private final List<InetAddress> localAddresses = new ArrayList<>();
    private final Map<String, CompletableFuture<InetSocketAddress>> pendingStun = new ConcurrentHashMap<>();
    private final AtomicInteger relayCounter = new AtomicInteger();
    private volatile boolean uniqueLoopbackBroken;
    private volatile List<String> advertised = List.of();

    public UdpPortMux(int port) {
        this.port = port;
        this.rakTarget = new InetSocketAddress(RAK_HOST, port);
        this.iceTarget = new InetSocketAddress(ICE_HOST, port);
    }

    /** Binds the public port on the configured address, or on every local IPv4 address for a wildcard. */
    public void bind(String configuredAddress) throws Exception {
        InetAddress configured = new InetSocketAddress(configuredAddress, 0).getAddress();
        if (configured == null) {
            throw new IllegalArgumentException("Cannot resolve Bedrock address " + configuredAddress);
        }
        if (configured.isAnyLocalAddress()) {
            localAddresses.addAll(localIPv4());
        } else {
            localAddresses.add(configured);
        }
        if (localAddresses.isEmpty()) {
            throw new IllegalStateException("No usable local IPv4 address found for the shared UDP port");
        }
        Exception lastError = null;
        for (InetAddress address : new ArrayList<>(localAddresses)) {
            try {
                publicChannels.add(bindPublic(address));
                info("public UDP socket bound on " + address.getHostAddress() + ":" + port
                    + " (RakNet -> " + RAK_HOST + ", NetherNet ICE -> " + ICE_HOST + ")");
            } catch (Exception e) {
                // one unusable interface (docker bridge, VPN) must not take the others down with it
                lastError = e;
                localAddresses.remove(address);
                info("could not bind UDP " + address.getHostAddress() + ":" + port + ": " + e);
            }
        }
        if (publicChannels.isEmpty()) {
            // free the threads, so that nothing is left holding the port before RakNet binds it itself
            close();
            throw lastError;
        }
        publicGroup.scheduleAtFixedRate(this::sweep, 5, 5, TimeUnit.SECONDS);
        publicGroup.scheduleAtFixedRate(this::reportStats, 10, 10, TimeUnit.SECONDS);
    }

    /** Right after a restart the old process may still hold the port for a few seconds, so wait for it. */
    private Channel bindPublic(InetAddress address) throws Exception {
        for (int attempt = 1; ; attempt++) {
            try {
                return new Bootstrap()
                    .group(publicGroup)
                    .channel(NioDatagramChannel.class)
                    .option(ChannelOption.SO_RCVBUF, 1 << 21)
                    .option(ChannelOption.SO_SNDBUF, 1 << 21)
                    .handler(new SimpleChannelInboundHandler<DatagramPacket>() {
                        @Override
                        protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket p) {
                            forward(ctx.channel(), p);
                        }
                    })
                    .bind(new InetSocketAddress(address, port)).sync().channel();
            } catch (Exception e) {
                if (attempt >= 30) throw e;
                info("UDP port " + port + " is busy, retry " + attempt + "/30 in 1s");
                Thread.sleep(1000);
            }
        }
    }

    /** Local addresses plus (optionally) the public address STUN sees for this very port, as "ip:port" entries. */
    public void discoverAdvertised(boolean useStun) {
        Set<String> result = new LinkedHashSet<>();
        for (InetAddress a : localAddresses) {
            result.add(a.getHostAddress() + ":" + port);
        }
        // Right after a restart STUN may not answer. Without the public address players get "Door", so ask again
        boolean havePublic = localAddresses.stream().anyMatch(UdpPortMux::isPublic);
        for (int attempt = 1; useStun && attempt <= 3; attempt++) {
            List<CompletableFuture<InetSocketAddress>> futures = new ArrayList<>();
            for (Channel channel : publicChannels) {
                for (String server : STUN_SERVERS) {
                    futures.add(stunQuery(channel, server));
                }
            }
            for (CompletableFuture<InetSocketAddress> f : futures) {
                try {
                    InetSocketAddress mapped = f.get(4, TimeUnit.SECONDS);
                    if (mapped != null) {
                        result.add(mapped.getAddress().getHostAddress() + ":" + mapped.getPort());
                    }
                } catch (Exception ignored) {
                    // that server did not answer: the others may
                }
            }
            if (havePublic || result.size() > localAddresses.size()) break;
            info("STUN did not answer, attempt " + attempt + "/3");
        }
        if (useStun && !havePublic && result.size() == localAddresses.size()) {
            info("public address is unknown: players from the internet may get \"Door\". "
                + "Set \"advertise-addresses\" in the Geyser config to your public ip:port");
        }
        this.advertised = List.copyOf(result);
    }

    private static boolean isPublic(InetAddress a) {
        byte[] b = a.getAddress();
        boolean carrierNat = b.length == 4 && (b[0] & 0xff) == 100 && (b[1] & 0xc0) == 64;
        return !a.isSiteLocalAddress() && !a.isLoopbackAddress() && !a.isLinkLocalAddress() && !carrierNat;
    }

    public List<String> advertisedAddresses() {
        return advertised;
    }

    private CompletableFuture<InetSocketAddress> stunQuery(Channel channel, String server) {
        CompletableFuture<InetSocketAddress> future = new CompletableFuture<>();
        try {
            int colon = server.lastIndexOf(':');
            InetSocketAddress target = new InetSocketAddress(server.substring(0, colon), Integer.parseInt(server.substring(colon + 1)));
            if (target.isUnresolved()) {
                future.complete(null);
                return future;
            }
            byte[] txid = new byte[12];
            new SecureRandom().nextBytes(txid);
            ByteBuf req = Unpooled.buffer(20);
            req.writeShort(0x0001).writeShort(0).writeInt(STUN_COOKIE).writeBytes(txid);
            String id = java.util.HexFormat.of().formatHex(txid);
            pendingStun.put(id, future);
            future.whenComplete((r, t) -> pendingStun.remove(id));
            channel.writeAndFlush(new DatagramPacket(req, target));
        } catch (Exception e) {
            future.complete(null);
        }
        return future;
    }

    /** Parses a STUN binding success response; returns true if it belonged to one of our queries. */
    private boolean handleStunResponse(ByteBuf b) {
        if (b.readableBytes() < 20 || b.getUnsignedShort(b.readerIndex()) != 0x0101) return false;
        byte[] txid = new byte[12];
        b.getBytes(b.readerIndex() + 8, txid);
        CompletableFuture<InetSocketAddress> future = pendingStun.get(java.util.HexFormat.of().formatHex(txid));
        if (future == null) return false;
        int end = b.readerIndex() + 20 + Math.min(b.getUnsignedShort(b.readerIndex() + 2), b.readableBytes() - 20);
        int pos = b.readerIndex() + 20;
        while (pos + 4 <= end) {
            int type = b.getUnsignedShort(pos);
            int len = b.getUnsignedShort(pos + 2);
            if (type == 0x0020 && len >= 8 && b.getUnsignedByte(pos + 5) == 0x01) {
                int xport = b.getUnsignedShort(pos + 6) ^ (STUN_COOKIE >>> 16);
                int xaddr = b.getInt(pos + 8) ^ STUN_COOKIE;
                byte[] ip = {(byte) (xaddr >>> 24), (byte) (xaddr >>> 16), (byte) (xaddr >>> 8), (byte) xaddr};
                try {
                    future.complete(new InetSocketAddress(InetAddress.getByAddress(ip), xport));
                } catch (Exception e) {
                    future.complete(null);
                }
                return true;
            }
            pos += 4 + ((len + 3) & ~3);
        }
        future.complete(null);
        return true;
    }

    /** WebRTC: STUN (magic cookie) or DTLS (first byte 20..63). RakNet client packets never start with 20..63. */
    private static boolean isIce(ByteBuf b) {
        int first = b.getUnsignedByte(b.readerIndex());
        if (first < 4 && b.readableBytes() >= 20 && b.getInt(b.readerIndex() + 4) == STUN_COOKIE) return true;
        return first >= 20 && first <= 63;
    }

    private void forward(Channel pub, DatagramPacket p) {
        ByteBuf buf = p.content();
        if (!buf.isReadable()) return;
        if (!pendingStun.isEmpty() && handleStunResponse(buf)) return;

        InetAddress ipAddress = p.sender().getAddress();
        long now = System.nanoTime();
        IpState ip = ipStates.computeIfAbsent(ipAddress, k -> new IpState(
            k.isAnyLocalAddress() || k.isLoopbackAddress() || k.isSiteLocalAddress() || k.isLinkLocalAddress()));
        if (!ip.packet(now)) {
            droppedLimit.incrementAndGet();
            return; // flood from this address
        }

        boolean ice = isIce(buf);
        Key key = new Key(p.sender(), ice);
        Session s = sessions.get(key);
        if (s == null) {
            // Only a packet that opens a handshake may create a relay socket
            if (!(ice ? opensIce(buf) : opensRakNet(buf))) {
                if (droppedUnknown.incrementAndGet() <= 20) {
                    debug("[UdpMux] " + "dropped " + buf.readableBytes() + " bytes from " + p.sender() + ": first byte 0x"
                        + Integer.toHexString(buf.getUnsignedByte(buf.readerIndex())) + " opens no RakNet/ICE handshake (classified as "
                        + (ice ? "ICE" : "RakNet") + ")");
                }
                return;
            }
            if (sessions.size() >= MAX_SESSIONS || !ip.openSession(now)) {
                droppedLimit.incrementAndGet();
                info("session limit reached for " + p.sender());
                return;
            }
            s = newSession(key, pub, ip);
            if (s == null) {
                ip.sessionClosed();
                info("could not create a relay socket for " + p.sender());
                return;
            }
            s.pingOnly = !ice && isPing(buf);
            sessions.put(key, s);
            if (!s.pingOnly) debug("[UdpMux] " + "new " + (ice ? "NetherNet(ICE)" : "RakNet") + " session from " + p.sender()
                + " via relay " + s.channel.localAddress());
        }
        (ice ? iceIn : rakIn).incrementAndGet();
        s.pub = pub;
        s.lastUsed = now;
        if (s.pingOnly && !(isPing(buf))) s.pingOnly = false;
        int inN = s.in.incrementAndGet();
        if (inN <= 10 && !s.pingOnly) {
            debug("[UdpMux] " + (ice ? "ICE" : "Rak") + " " + p.sender() + " -> server #" + inN + ": 0x"
                + Integer.toHexString(buf.getUnsignedByte(buf.readerIndex())) + ", " + buf.readableBytes() + " bytes");
        }
        s.channel.writeAndFlush(new DatagramPacket(buf.retain(), ice ? iceTarget : rakTarget));
    }

    private Session newSession(Key key, Channel pub, IpState ip) {
        Session s = new Session(ip);
        s.pub = pub;
        Bootstrap bootstrap = new Bootstrap()
            .group(sessionGroup)
            .channel(NioDatagramChannel.class)
            .handler(new SimpleChannelInboundHandler<DatagramPacket>() {
                @Override
                protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket r) {
                    s.lastUsed = System.nanoTime();
                    (key.ice() ? iceOut : rakOut).incrementAndGet();
                    int outN = s.out.incrementAndGet();
                    if (outN <= 10 && !s.pingOnly) {
                        debug("[UdpMux] " + (key.ice() ? "ICE" : "Rak") + " server -> " + key.client() + " #" + outN + ": 0x"
                            + Integer.toHexString(r.content().getUnsignedByte(r.content().readerIndex())) + ", "
                            + r.content().readableBytes() + " bytes");
                    }
                    s.pub.writeAndFlush(new DatagramPacket(r.content().retain(), key.client()));
                }
            });
        try {
            if (!uniqueLoopbackBroken) {
                try {
                    // A distinct loopback source per client, so per-address limits in Geyser still tell players apart
                    s.channel = bootstrap.bind(new InetSocketAddress(uniqueLoopback(), 0)).sync().channel();
                } catch (Exception e) {
                    uniqueLoopbackBroken = true;
                    debug("UdpMux: unique loopback sources unavailable, using 127.0.0.1: " + e);
                }
            }
            if (s.channel == null) {
                s.channel = bootstrap.bind(new InetSocketAddress(RAK_HOST, 0)).sync().channel();
            }
            return s;
        } catch (Exception e) {
            debug("UdpMux: could not create relay socket: " + e);
            return null;
        }
    }

    private InetAddress uniqueLoopback() throws Exception {
        int n = relayCounter.getAndIncrement() & 0x7FFFFFF;
        int o4 = n % 254 + 1;
        int o3 = (n / 254) % 256;
        int o2 = 16 + (n / (254 * 256)) % 100;
        return InetAddress.getByAddress(new byte[]{127, (byte) o2, (byte) o3, (byte) o4});
    }

    private void sweep() {
        long now = System.nanoTime();
        sessions.entrySet().removeIf(e -> {
            Session session = e.getValue();
            if (now - session.lastUsed > (session.pingOnly ? PING_IDLE_NANOS : IDLE_NANOS)) {
                if (!session.pingOnly) debug("[UdpMux] " + "session " + e.getKey().client() + (e.getKey().ice() ? " (ICE)" : " (RakNet)")
                    + " closed by idle: packets from client=" + session.in + ", from server=" + session.out);
                session.channel.close();
                session.ip.sessionClosed();
                return true;
            }
            return false;
        });
        ipStates.values().removeIf(state -> state.idle(now));
    }

    public void close() {
        // wait until the sockets are really closed, so that a reload can bind the port again
        publicChannels.forEach(c -> c.close().awaitUninterruptibly(2, TimeUnit.SECONDS));
        publicChannels.clear();
        sessions.values().forEach(s -> s.channel.close());
        sessions.clear();
        publicGroup.shutdownGracefully(0, 500, TimeUnit.MILLISECONDS);
        sessionGroup.shutdownGracefully(0, 500, TimeUnit.MILLISECONDS);
    }

    private static List<InetAddress> localIPv4() {
        List<InetAddress> result = new ArrayList<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                    if (a instanceof Inet4Address && !a.isLinkLocalAddress()) result.add(a);
                }
            }
        } catch (SocketException ignored) {
            // empty list is reported by the caller
        }
        return result;
    }
}
