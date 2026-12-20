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

package org.geysermc.geyser.network;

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
    private static final List<String> STUN_SERVERS = List.of("stun.l.google.com:19302", "stun.cloudflare.com:3478");

    /** Shared mode is automatic when "both" is configured with one port for both; -DgeyserSharedPort=false turns it off. */
    public static boolean enabled(GeyserConfig config) {
        GeyserConfig.BedrockConfig b = config.bedrock();
        int icePort = b.webrtcPort() == 0 ? b.port() : b.webrtcPort();
        return !"false".equalsIgnoreCase(System.getProperty("geyserSharedPort"))
            && b.transport().raknet() && b.transport().nethernet()
            && icePort == b.raknetPort();
    }

    private record Key(InetSocketAddress client, boolean ice) {}

    private static final class Session {
        volatile Channel channel;
        volatile Channel pub;
        volatile long lastUsed = System.nanoTime();
    }

    private final int port;
    private final InetSocketAddress rakTarget;
    private final InetSocketAddress iceTarget;
    private final EventLoopGroup publicGroup = new NioEventLoopGroup(2, new DefaultThreadFactory("UdpMux-public", true));
    private final EventLoopGroup sessionGroup = new NioEventLoopGroup(2, new DefaultThreadFactory("UdpMux-session", true));
    private final Map<Key, Session> sessions = new ConcurrentHashMap<>();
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
        for (InetAddress address : localAddresses) {
            Channel channel = new Bootstrap()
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
            publicChannels.add(channel);
        }
        publicGroup.scheduleAtFixedRate(this::sweep, 15, 15, TimeUnit.SECONDS);
    }

    /** Local addresses plus (optionally) the public address STUN sees for this very port, as "ip:port" entries. */
    public void discoverAdvertised(boolean useStun) {
        Set<String> result = new LinkedHashSet<>();
        for (InetAddress a : localAddresses) {
            result.add(a.getHostAddress() + ":" + port);
        }
        if (useStun) {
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
        }
        this.advertised = List.copyOf(result);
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

        boolean ice = isIce(buf);
        Key key = new Key(p.sender(), ice);
        Session s = sessions.get(key);
        if (s == null) {
            s = newSession(key, pub);
            if (s == null) return;
            sessions.put(key, s);
        }
        s.pub = pub;
        s.lastUsed = System.nanoTime();
        s.channel.writeAndFlush(new DatagramPacket(buf.retain(), ice ? iceTarget : rakTarget));
    }

    private Session newSession(Key key, Channel pub) {
        Session s = new Session();
        s.pub = pub;
        Bootstrap bootstrap = new Bootstrap()
            .group(sessionGroup)
            .channel(NioDatagramChannel.class)
            .handler(new SimpleChannelInboundHandler<DatagramPacket>() {
                @Override
                protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket r) {
                    s.lastUsed = System.nanoTime();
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
                    GeyserImpl.getInstance().getLogger().debug("UdpMux: unique loopback sources unavailable, using 127.0.0.1: " + e);
                }
            }
            if (s.channel == null) {
                s.channel = bootstrap.bind(new InetSocketAddress(RAK_HOST, 0)).sync().channel();
            }
            return s;
        } catch (Exception e) {
            GeyserImpl.getInstance().getLogger().debug("UdpMux: could not create relay socket: " + e);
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
            if (now - e.getValue().lastUsed > IDLE_NANOS) {
                e.getValue().channel.close();
                return true;
            }
            return false;
        });
    }

    public void close() {
        publicChannels.forEach(Channel::close);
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
