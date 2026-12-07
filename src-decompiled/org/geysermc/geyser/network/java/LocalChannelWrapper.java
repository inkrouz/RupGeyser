package org.geysermc.geyser.network.java;

import io.netty.channel.DefaultChannelPipeline;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import java.net.InetSocketAddress;
import java.util.Objects;

public class LocalChannelWrapper extends LocalChannel {
   private final ChannelWrapper wrapper;
   private volatile ChannelWrapper tempWrapper;

   public LocalChannelWrapper(LocalServerChannel parent, LocalChannel peer) {
      super(parent, peer);
      this.wrapper = Objects.requireNonNullElseGet(this.tempWrapper, () -> new ChannelWrapper(this));
      this.wrapper.remoteAddress(new InetSocketAddress(0));
   }

   public ChannelWrapper wrapper() {
      return this.wrapper;
   }

   protected DefaultChannelPipeline newChannelPipeline() {
      if (this.wrapper != null) {
         return new DefaultChannelPipelinePublic(this.wrapper);
      } else if (this.tempWrapper != null) {
         return new DefaultChannelPipelinePublic(this.tempWrapper);
      } else {
         this.tempWrapper = new ChannelWrapper(this);
         return new DefaultChannelPipelinePublic(this.tempWrapper);
      }
   }
}
