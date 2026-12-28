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
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.DefaultThreadFactory;
import io.netty.util.concurrent.ScheduledFuture;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Sits first in the pipeline of every connection to the Java server's TCP port and looks at the first bytes:
 * <ul>
 *     <li>a Java Edition connection is passed on untouched (immediately for anything but a few ASCII letters);</li>
 *     <li>an HTTP request (NetherNet signaling) is relayed to the built-in signaling on loopback, with the client
 *     address put in {@code X-Forwarded-For} (the header is rewritten and every request gets its own connection);</li>
 *     <li>a TLS handshake is relayed as it is, for signaling with HTTPS.</li>
 * </ul>
 * Relayed connections are limited per address, in total, in header size, in bytes, and in time.
 */
public final class TcpDemuxHandler extends ChannelInboundHandlerAdapter {
    public static final String NAME = "geyser-tcp-demux";

    static final int MAX_HEADER = 8192;
    static final int MAX_UPSTREAM = 256 * 1024;
    static final int DECISION_TIMEOUT_SECONDS = 5;
    static final int LIFETIME_SECONDS = 30;

    private static final String[] HTTP_PREFIXES = {"GET ", "POST", "PUT ", "HEAD", "OPTI", "DELE", "PATC", "PRI "};
    private static final Set<String> STRIPPED = Set.of("x-forwarded-for", "x-forwarded-host", "x-forwarded-proto",
        "x-forwarded-port", "forwarded", "x-real-ip", "connection", "proxy-connection", "keep-alive", "upgrade", "te", "trailer");

    private static volatile EventLoopGroup backendGroup;

    private static EventLoopGroup backendGroup() {
        EventLoopGroup group = backendGroup;
        if (group == null) {
            synchronized (TcpDemuxHandler.class) {
                group = backendGroup;
                if (group == null) {
                    backendGroup = group = new NioEventLoopGroup(2, new DefaultThreadFactory("GeyserTcpDemux", true));
                }
            }
        }
        return group;
    }

    private static void log(String message) {
        try {
            org.geysermc.geyser.GeyserImpl g = org.geysermc.geyser.GeyserImpl.getInstance();
            if (g != null) g.getLogger().info("[TcpDemux] " + message);
        } catch (Throwable ignored) {
            // no Geyser around (tests)
        }
    }

    private boolean websocket;
    private boolean logged;
    private static final java.util.concurrent.atomic.AtomicInteger SEEN = new java.util.concurrent.atomic.AtomicInteger();

    private enum State { UNDECIDED, HEADER, PROXY, PASS }

    private final InetSocketAddress backend;
    private final TcpDemuxLimits limits;

    private State state = State.UNDECIDED;
    private ByteBuf cumulation;
    private InetAddress acquired;
    private Channel backendChannel;
    private List<Object> pending;
    private int upstreamBytes;
    private ScheduledFuture<?> timeout;
    private ScheduledFuture<?> lifetime;

    public TcpDemuxHandler(InetSocketAddress backend, TcpDemuxLimits limits) {
        this.backend = backend;
        this.limits = limits;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (!(msg instanceof ByteBuf in)) {
            ctx.fireChannelRead(msg);
            return;
        }
        switch (state) {
            case PASS -> ctx.fireChannelRead(in);
            case PROXY -> upstream(ctx, in);
            default -> {
                if (cumulation == null) {
                    cumulation = ctx.alloc().buffer(Math.max(16, in.readableBytes()));
                }
                cumulation.writeBytes(in);
                in.release();
                if (state == State.UNDECIDED) {
                    decide(ctx);
                }
                if (state == State.HEADER) {
                    tryConnectHttp(ctx);
                }
            }
        }
    }

    private void decide(ChannelHandlerContext ctx) {
        int ri = cumulation.readerIndex();
        int n = cumulation.readableBytes();
        if (!logged && SEEN.incrementAndGet() <= 40) {
            logged = true;
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < Math.min(n, 8); i++) hex.append(String.format("%02x ", cumulation.getUnsignedByte(ri + i)));
            log("TCP connection #" + SEEN.get() + " from " + ipString(ctx) + ", first bytes: " + hex.toString().trim());
        }
        int b0 = cumulation.getUnsignedByte(ri);

        if (b0 == 0x16) { // TLS handshake record, or a Java packet of length 22 (then the packet id is 0)
            if (n < 2) {
                armTimeout(ctx);
                return;
            }
            if (cumulation.getUnsignedByte(ri + 1) == 0x03) {
                startRelay(ctx, false);
            } else {
                pass(ctx);
            }
            return;
        }
        if (b0 != 'G' && b0 != 'P' && b0 != 'H' && b0 != 'O' && b0 != 'D') {
            pass(ctx);
            return;
        }
        if (n >= 2 && cumulation.getUnsignedByte(ri + 1) < 0x20) {
            pass(ctx); // Java handshake: length, then packet id 0
            return;
        }
        if (n < 4) {
            armTimeout(ctx);
            return;
        }
        String head = cumulation.toString(ri, 4, StandardCharsets.US_ASCII);
        for (String prefix : HTTP_PREFIXES) {
            if (prefix.equals(head)) {
                startRelay(ctx, true);
                return;
            }
        }
        pass(ctx);
    }

    private void pass(ChannelHandlerContext ctx) {
        state = State.PASS;
        cancelTimeout();
        ByteBuf buf = cumulation;
        cumulation = null;
        ctx.fireChannelRead(buf);
        ctx.pipeline().remove(this);
    }

    private void startRelay(ChannelHandlerContext ctx, boolean http) {
        InetAddress ip = remoteIp(ctx);
        if (ip == null || !limits.acquire(ip)) {
            log("connection limit reached for " + ipString(ctx) + ", closed");
            ctx.close();
            return;
        }
        acquired = ip;
        {
            int ri = cumulation.readerIndex();
            int eol = ByteBufUtil.indexOf(Unpooled.copiedBuffer("\r\n", StandardCharsets.US_ASCII), cumulation);
            int len = Math.min(eol < 0 ? cumulation.readableBytes() : eol, 100);
            log((http ? "HTTP" : "TLS") + " from " + ip.getHostAddress() + " goes to NetherNet signaling: "
                + cumulation.toString(ri, len, StandardCharsets.ISO_8859_1).replaceAll("[^\\x20-\\x7e]", "?"));
        }
        armTimeout(ctx);
        // Everything of the Java server is bypassed from here on
        for (String name : new ArrayList<>(ctx.pipeline().names())) {
            if (!name.equals(ctx.name())) {
                try {
                    ctx.pipeline().remove(name);
                } catch (Exception ignored) {
                    // already gone
                }
            }
        }
        ctx.channel().config().setAutoRead(true);
        if (http) {
            state = State.HEADER;
        } else {
            ByteBuf first = cumulation;
            cumulation = null;
            connect(ctx, first);
        }
    }

    private void tryConnectHttp(ChannelHandlerContext ctx) {
        int end = ByteBufUtil.indexOf(Unpooled.copiedBuffer("\r\n\r\n", StandardCharsets.US_ASCII), cumulation);
        if (end < 0) {
            if (cumulation.readableBytes() > MAX_HEADER) {
                ctx.close();
            }
            return;
        }
        if (end > MAX_HEADER) {
            ctx.close();
            return;
        }
        String head = cumulation.toString(0, end, StandardCharsets.ISO_8859_1);
        websocket = head.toLowerCase(Locale.ROOT).contains("upgrade: websocket");
        byte[] rewritten = rewriteHeader(head, ipString(ctx));
        ByteBuf first = ctx.alloc().buffer(rewritten.length + cumulation.readableBytes() - end - 4);
        first.writeBytes(rewritten);
        first.writeBytes(cumulation, end + 4, cumulation.readableBytes() - end - 4);
        cumulation.release();
        cumulation = null;
        connect(ctx, first);
    }

    private void connect(ChannelHandlerContext ctx, ByteBuf first) {
        Channel client = ctx.channel();
        cancelTimeout();
        client.config().setAutoRead(false);
        pending = new ArrayList<>();
        pending.add(first);
        state = State.PROXY;
        lifetime = ctx.executor().schedule(() -> ctx.close(), websocket ? 600 : LIFETIME_SECONDS, TimeUnit.SECONDS);

        new Bootstrap()
            .group(backendGroup())
            .channel(NioSocketChannel.class)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 3000)
            .handler(new ChannelInitializer<Channel>() {
                @Override
                protected void initChannel(Channel ch) {
                    ch.pipeline().addLast(new BackendRelay(client));
                }
            })
            .connect(backend)
            .addListener((ChannelFutureListener) f -> client.eventLoop().execute(() -> {
                if (!f.isSuccess() || !client.isActive()) {
                    log("could not reach built-in signaling at " + backend + ": " + (f.isSuccess() ? "client already gone" : f.cause()));
                    f.channel().close();
                    releasePending();
                    ctx.close();
                    return;
                }
                backendChannel = f.channel();
                for (Object o : pending) {
                    backendChannel.write(o);
                }
                pending.clear();
                backendChannel.flush();
                client.config().setAutoRead(true);
            }));
    }

    private void upstream(ChannelHandlerContext ctx, ByteBuf in) {
        upstreamBytes += in.readableBytes();
        if (upstreamBytes > (websocket ? MAX_UPSTREAM * 16 : MAX_UPSTREAM)) {
            in.release();
            ctx.close();
            return;
        }
        if (backendChannel == null) {
            pending.add(in);
        } else {
            backendChannel.writeAndFlush(in);
        }
    }

    private void armTimeout(ChannelHandlerContext ctx) {
        if (timeout == null) {
            timeout = ctx.executor().schedule(() -> ctx.close(), DECISION_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }
    }

    private void cancelTimeout() {
        if (timeout != null) {
            timeout.cancel(false);
            timeout = null;
        }
    }

    private void releasePending() {
        if (pending != null) {
            pending.forEach(o -> io.netty.util.ReferenceCountUtil.release(o));
            pending.clear();
        }
    }

    private void cleanup() {
        cancelTimeout();
        if (lifetime != null) {
            lifetime.cancel(false);
            lifetime = null;
        }
        if (cumulation != null) {
            cumulation.release();
            cumulation = null;
        }
        releasePending();
        if (backendChannel != null) {
            backendChannel.close();
        }
        if (acquired != null) {
            limits.release(acquired);
            acquired = null;
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        cleanup();
        ctx.fireChannelInactive();
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) {
        if (state == State.PASS) {
            cleanup();
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        if (state == State.PASS || state == State.UNDECIDED && acquired == null) {
            ctx.fireExceptionCaught(cause);
        } else {
            ctx.close();
        }
    }

    private static InetAddress remoteIp(ChannelHandlerContext ctx) {
        return ctx.channel().remoteAddress() instanceof InetSocketAddress a ? a.getAddress() : null;
    }

    private static String ipString(ChannelHandlerContext ctx) {
        InetAddress ip = remoteIp(ctx);
        String s = ip == null ? "unknown" : ip.getHostAddress();
        int scope = s.indexOf('%');
        return scope >= 0 ? s.substring(0, scope) : s;
    }

    /**
     * Rewrites the header block of the one request a connection carries: client-supplied forwarding headers are
     * dropped (they could fake the address), the real address is added, and the connection is closed afterwards so
     * a second request cannot slip past this rewrite.
     */
    static byte[] rewriteHeader(String head, String ip) {
        String[] lines = head.split("\r\n", -1);
        boolean ws = head.toLowerCase(Locale.ROOT).contains("upgrade: websocket");
        StringBuilder sb = new StringBuilder(head.length() + 64);
        sb.append(lines[0]).append("\r\n");
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            if (line.isEmpty() || line.charAt(0) == ' ' || line.charAt(0) == '\t') {
                continue; // obsolete line folding is not worth the smuggling risk
            }
            int colon = line.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            if (STRIPPED.contains(name) && !(ws && (name.equals("connection") || name.equals("upgrade")))) {
                continue;
            }
            sb.append(line).append("\r\n");
        }
        sb.append("X-Forwarded-For: ").append(ip).append(ws ? "\r\n\r\n" : "\r\nConnection: close\r\n\r\n");
        return sb.toString().getBytes(StandardCharsets.ISO_8859_1);
    }

    private static final class BackendRelay extends ChannelInboundHandlerAdapter {
        private final Channel client;

        BackendRelay(Channel client) {
            this.client = client;
        }

        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            client.writeAndFlush(msg);
        }

        @Override
        public void channelInactive(ChannelHandlerContext ctx) {
            client.writeAndFlush(Unpooled.EMPTY_BUFFER).addListener(ChannelFutureListener.CLOSE);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            ctx.close();
        }
    }
}
