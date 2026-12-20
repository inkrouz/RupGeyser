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

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TcpDemuxHandlerTest {
    @Test
    void rewritesForwardingHeaders() {
        String head = "GET /v1/join HTTP/1.1\r\nHost: play.example.com\r\nX-Forwarded-For: 6.6.6.6\r\nx-real-ip: 7.7.7.7\r\n"
            + "Forwarded: for=8.8.8.8\r\nConnection: keep-alive\r\n folded: header\r\nAccept: */*";
        String out = new String(TcpDemuxHandler.rewriteHeader(head, "1.2.3.4"), StandardCharsets.ISO_8859_1);
        assertFalse(out.contains("6.6.6.6"));
        assertFalse(out.contains("7.7.7.7"));
        assertFalse(out.contains("8.8.8.8"));
        assertFalse(out.contains("keep-alive"));
        assertFalse(out.contains("folded"));
        assertTrue(out.contains("Host: play.example.com\r\n"));
        assertTrue(out.contains("Accept: */*\r\n"));
        assertTrue(out.contains("X-Forwarded-For: 1.2.3.4\r\n"));
        assertTrue(out.contains("Connection: close\r\n"));
        assertTrue(out.endsWith("\r\n\r\n"));
        assertEquals(1, out.split("X-Forwarded-For", -1).length - 1);
    }

    /** A "Java server" that answers JAVA-OK to anything, and a "signaling" that answers HTTP-OK, behind the demux. */
    private static final class Env implements AutoCloseable {
        final EventLoopGroup group = new NioEventLoopGroup(1);
        final ServerSocket signaling;
        final BlockingQueue<String> requests = new LinkedBlockingQueue<>();
        final Channel server;
        final int port;

        Env(TcpDemuxLimits limits) throws Exception {
            signaling = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
            Thread backend = new Thread(() -> {
                while (!signaling.isClosed()) {
                    try (Socket s = signaling.accept()) {
                        s.setSoTimeout(2000);
                        ByteArrayOutputStream request = new ByteArrayOutputStream();
                        InputStream in = s.getInputStream();
                        int b;
                        while ((b = in.read()) != -1) {
                            request.write(b);
                            String text = request.toString(StandardCharsets.ISO_8859_1);
                            if (text.endsWith("\r\n\r\n")) break;
                        }
                        requests.add(request.toString(StandardCharsets.ISO_8859_1));
                        s.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 7\r\nConnection: close\r\n\r\nHTTP-OK"
                            .getBytes(StandardCharsets.ISO_8859_1));
                    } catch (Exception ignored) {
                        // closed
                    }
                }
            }, "fake-signaling");
            backend.setDaemon(true);
            backend.start();

            InetSocketAddress backendAddress = new InetSocketAddress(InetAddress.getLoopbackAddress(), signaling.getLocalPort());
            server = new ServerBootstrap()
                .group(group)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<Channel>() {
                    @Override
                    protected void initChannel(Channel ch) {
                        ch.pipeline().addLast("java", new ChannelInboundHandlerAdapter() {
                            @Override
                            public void channelRead(ChannelHandlerContext ctx, Object msg) {
                                ((ByteBuf) msg).release();
                                ctx.writeAndFlush(Unpooled.copiedBuffer("JAVA-OK", StandardCharsets.US_ASCII));
                            }
                        });
                        ch.pipeline().addFirst(TcpDemuxHandler.NAME, new TcpDemuxHandler(backendAddress, limits));
                    }
                })
                .bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0)).sync().channel();
            port = ((InetSocketAddress) server.localAddress()).getPort();
        }

        Socket connect() throws Exception {
            Socket s = new Socket(InetAddress.getLoopbackAddress(), port);
            s.setSoTimeout(3000);
            return s;
        }

        @Override
        public void close() throws Exception {
            server.close();
            signaling.close();
            group.shutdownGracefully(0, 200, TimeUnit.MILLISECONDS);
        }
    }

    private static String readAll(Socket s) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream in = s.getInputStream();
        byte[] buf = new byte[512];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
        }
        return out.toString(StandardCharsets.ISO_8859_1);
    }

    private static String readJava(Socket s) throws Exception {
        byte[] buf = new byte[7];
        int off = 0;
        while (off < 7) {
            int n = s.getInputStream().read(buf, off, 7 - off);
            if (n < 0) break;
            off += n;
        }
        return new String(buf, 0, off, StandardCharsets.US_ASCII);
    }

    @Test
    void javaTrafficIsPassedOnUntouched() throws Exception {
        try (Env env = new Env(new TcpDemuxLimits())) {
            // an ordinary handshake: length, packet id 0
            try (Socket s = env.connect()) {
                s.getOutputStream().write(new byte[]{0x10, 0x00, 0x7f, 0x09, 'l', 'o', 'c', 'a', 'l', 'h', 'o', 's', 't'});
                assertEquals("JAVA-OK", readJava(s));
            }
            // a handshake whose length byte happens to be an ASCII letter ('G' = 71)
            try (Socket s = env.connect()) {
                s.getOutputStream().write(new byte[]{71, 0x00, 0x7f, 0x09, 1, 2, 3});
                assertEquals("JAVA-OK", readJava(s));
            }
            // the legacy server list ping
            try (Socket s = env.connect()) {
                s.getOutputStream().write(new byte[]{(byte) 0xfe, 0x01});
                assertEquals("JAVA-OK", readJava(s));
            }
            assertTrue(env.requests.isEmpty());
        }
    }

    @Test
    void httpGoesToTheSignalingWithTheRealAddress() throws Exception {
        try (Env env = new Env(new TcpDemuxLimits())) {
            try (Socket s = env.connect()) {
                s.getOutputStream().write(("GET /v1/join HTTP/1.1\r\nHost: x\r\nX-Forwarded-For: 6.6.6.6\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
                assertTrue(readAll(s).endsWith("HTTP-OK"));
            }
            String request = env.requests.poll(2, TimeUnit.SECONDS);
            assertNotNull(request);
            assertTrue(request.startsWith("GET /v1/join HTTP/1.1\r\n"));
            assertTrue(request.contains("X-Forwarded-For: 127.0.0.1\r\n"));
            assertFalse(request.contains("6.6.6.6"));
            assertTrue(request.contains("Connection: close"));
            assertTrue(request.contains("Host: x"));
        }
    }

    @Test
    void aRequestArrivingInPiecesStillWorks() throws Exception {
        try (Env env = new Env(new TcpDemuxLimits())) {
            try (Socket s = env.connect()) {
                s.setTcpNoDelay(true);
                s.getOutputStream().write("GE".getBytes(StandardCharsets.US_ASCII));
                s.getOutputStream().flush();
                Thread.sleep(250);
                s.getOutputStream().write("T /v1/join HTTP/1.1\r\nHo".getBytes(StandardCharsets.US_ASCII));
                s.getOutputStream().flush();
                Thread.sleep(250);
                s.getOutputStream().write("st: x\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
                assertTrue(readAll(s).endsWith("HTTP-OK"));
            }
        }
    }

    @Test
    void tlsIsRelayedAsItIs() throws Exception {
        try (Env env = new Env(new TcpDemuxLimits())) {
            try (Socket s = env.connect()) {
                // not a real handshake: the fake signaling just needs to see the bytes arrive untouched
                s.getOutputStream().write(new byte[]{0x16, 0x03, 0x01, 0x00, 0x04, 1, 2, 3, 4, '\r', '\n', '\r', '\n'});
                readAll(s);
            }
            String seen = env.requests.poll(2, TimeUnit.SECONDS);
            assertNotNull(seen);
            assertEquals(0x16, seen.charAt(0));
            assertEquals(0x03, seen.charAt(1));
        }
    }

    @Test
    void slowConnectionsAreCappedPerAddress() throws Exception {
        try (Env env = new Env(new TcpDemuxLimits(3, 100, 100, 100.0))) {
            List<Socket> sockets = new ArrayList<>();
            try {
                for (int i = 0; i < 6; i++) {
                    Socket s = env.connect();
                    s.setSoTimeout(1500);
                    s.getOutputStream().write("GET / HTTP/1.1\r\nHost: x\r\n".getBytes(StandardCharsets.US_ASCII)); // never finished
                    sockets.add(s);
                    Thread.sleep(50);
                }
                int closed = 0;
                for (Socket s : sockets) {
                    try {
                        if (s.getInputStream().read() == -1) closed++;
                    } catch (SocketTimeoutException stillOpen) {
                        // held, within the cap
                    } catch (java.net.SocketException reset) {
                        closed++;
                    }
                }
                assertEquals(3, closed, "connections beyond the per-address cap must be dropped");
            } finally {
                for (Socket s : sockets) s.close();
            }
        }
    }

    @Test
    void oversizedHeadersAreRejected() throws Exception {
        try (Env env = new Env(new TcpDemuxLimits())) {
            try (Socket s = env.connect()) {
                s.getOutputStream().write(("GET / HTTP/1.1\r\nX: " + "a".repeat(TcpDemuxHandler.MAX_HEADER + 500) + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
                try {
                    assertEquals(-1, s.getInputStream().read());
                } catch (java.net.SocketException reset) {
                    // closed with a reset: also fine
                }
            }
            assertTrue(env.requests.isEmpty());
        }
    }
}
