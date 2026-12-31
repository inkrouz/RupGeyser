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

package org.geysermc.geyser.platform.spigot;

import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.ServerSocketChannel;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.network.bedrock.SharedTcpPort;
import org.geysermc.geyser.network.bedrock.TcpDemuxHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * Lets NetherNet's built-in signaling use the Java server's TCP port. A {@link TcpDemuxHandler} is put in front of
 * every connection the Java server accepts: Java Edition traffic carries on as before, and HTTP(S) signaling
 * requests are relayed to the built-in signaling on loopback.
 */
public final class GeyserSpigotTcpShare {
    private static final String ACCEPTOR_NAME = "geyser-tcp-share";

    private final List<Runnable> undo = new ArrayList<>();

    @SuppressWarnings("unchecked")
    public boolean install(GeyserLogger logger, int signalingPort) {
        try {
            Class<?> serverClazz = Class.forName("net.minecraft.server.MinecraftServer");
            Object server = serverClazz.getDeclaredMethod("getServer").invoke(null);
            Object connection = null;
            for (Method m : serverClazz.getDeclaredMethods()) {
                String type = m.getReturnType().getSimpleName();
                if ((type.equals("ServerConnection") || type.equals("ServerConnectionListener")) && m.getParameterTypes().length == 0) {
                    connection = m.invoke(server);
                }
            }
            if (connection == null) {
                logger.warning("[TcpShare] NetherNet signaling cannot share the Java TCP port: ServerConnection not found on this server build");
                return false;
            }

            List<ChannelFuture> listening = null;
            for (Field field : connection.getClass().getDeclaredFields()) {
                if (field.getType() != List.class) continue;
                Type generic = field.getGenericType();
                if (!(generic instanceof ParameterizedType parameterized) || parameterized.getActualTypeArguments()[0] != ChannelFuture.class) continue;
                field.setAccessible(true);
                listening = (List<ChannelFuture>) field.get(connection);
                break;
            }
            if (listening == null) {
                logger.warning("[TcpShare] NetherNet signaling cannot share the Java TCP port: listening channels not found on this server build");
                return false;
            }

            int internal = SharedTcpPort.reservePort();
            int javaPort = -1;
            for (ChannelFuture future : listening) {
                if (future.channel().localAddress() instanceof InetSocketAddress address) {
                    javaPort = address.getPort();
                    break;
                }
            }
            // Signaling on its own port does not listen on the internal one: relay to where it really is
            if (javaPort != -1 && signalingPort != javaPort) {
                internal = signalingPort;
            }
            InetSocketAddress backend = new InetSocketAddress(InetAddress.getLoopbackAddress(), internal);
            for (ChannelFuture future : new ArrayList<>(listening)) {
                Channel channel = future.channel();
                if (!(channel instanceof ServerSocketChannel)) continue;
                if (javaPort == -1 && channel.localAddress() instanceof InetSocketAddress address) {
                    javaPort = address.getPort();
                }
                channel.pipeline().addFirst(ACCEPTOR_NAME, new Acceptor(backend));
                undo.add(() -> {
                    try {
                        channel.pipeline().remove(ACCEPTOR_NAME);
                    } catch (Exception ignored) {
                        // already removed
                    }
                });
            }
            if (javaPort == -1) {
                logger.warning("[TcpShare] no listening server socket found on this server build, NetherNet signaling cannot share the Java TCP port");
                uninstall();
                return false;
            }
            SharedTcpPort.activate(internal, javaPort);
            logger.info("Java TCP port " + javaPort + " can also take NetherNet signaling (internal port " + internal + ")");
            return true;
        } catch (Throwable t) {
            logger.warning("[TcpShare] could not be installed: " + t);
            uninstall();
            return false;
        }
    }

    public void uninstall() {
        undo.forEach(Runnable::run);
        undo.clear();
        SharedTcpPort.deactivate();
    }

    @ChannelHandler.Sharable
    private static final class Acceptor extends ChannelInboundHandlerAdapter {
        private static final java.util.concurrent.atomic.AtomicInteger SEEN = new java.util.concurrent.atomic.AtomicInteger();
        private final InetSocketAddress backend;

        Acceptor(InetSocketAddress backend) {
            this.backend = backend;
        }

        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            if (msg instanceof Channel child) {
                if (SEEN.incrementAndGet() <= 5) {
                    org.geysermc.geyser.GeyserImpl.getInstance().getLogger().info("[TcpShare] hooked a new TCP connection from " + child.remoteAddress());
                }
                child.pipeline().addLast(new ChannelInitializer<Channel>() {
                    @Override
                    protected void initChannel(Channel ch) {
                        ch.pipeline().addFirst(TcpDemuxHandler.NAME, new TcpDemuxHandler(backend, SharedTcpPort.LIMITS));
                    }
                });
            }
            ctx.fireChannelRead(msg);
        }
    }
}
