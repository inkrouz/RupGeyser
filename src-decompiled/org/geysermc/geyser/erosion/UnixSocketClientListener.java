package org.geysermc.geyser.erosion;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.EpollDomainSocketChannel;
import io.netty.channel.epoll.EpollEventLoopGroup;
import java.net.SocketAddress;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.erosion.netty.impl.AbstractUnixSocketListener;
import org.geysermc.erosion.packet.geyserbound.GeyserboundPacketHandler;

public final class UnixSocketClientListener extends AbstractUnixSocketListener {
   private EventLoopGroup eventLoopGroup;

   public void initializeEventLoopGroup() {
      if (this.eventLoopGroup == null) {
         this.eventLoopGroup = new EpollEventLoopGroup();
      }
   }

   public void createClient(GeyserboundPacketHandler handler, SocketAddress address) {
      this.initializeEventLoopGroup();
      ((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().channel(EpollDomainSocketChannel.class)).handler(new ChannelInitializer<Channel>() {
         protected void initChannel(@NonNull Channel ch) {
            UnixSocketClientListener.this.initPipeline(ch, handler);
         }
      })).group(this.eventLoopGroup.next())).connect(address).syncUninterruptibly().channel();
   }

   @Override
   public void close() {
      if (this.eventLoopGroup != null) {
         this.eventLoopGroup.shutdownGracefully();
      }
   }
}
