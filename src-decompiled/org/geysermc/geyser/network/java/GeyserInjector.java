package org.geysermc.geyser.network.java;

import io.netty.channel.ChannelFuture;
import java.net.SocketAddress;
import lombok.Generated;
import org.geysermc.geyser.GeyserBootstrap;

public abstract class GeyserInjector {
   protected ChannelFuture localChannel;
   protected SocketAddress serverSocketAddress;

   public void initializeLocalChannel(GeyserBootstrap bootstrap) {
      if (!bootstrap.config().advanced().java().useDirectConnection()) {
         bootstrap.getGeyserLogger().debug("Disabling direct injection!");
      } else if (this.localChannel != null) {
         bootstrap.getGeyserLogger()
            .warning(
               "Geyser attempted to inject into the server connection handler twice! Please ensure you aren't using /reload or any plugin that (re)loads Geyser after the server has started."
            );
      } else {
         try {
            this.initializeLocalChannel0(bootstrap);
            bootstrap.getGeyserLogger().debug("Local injection succeeded!");
         } catch (Exception var3) {
            var3.printStackTrace();
            this.shutdown();
         }
      }
   }

   protected abstract void initializeLocalChannel0(GeyserBootstrap bootstrap) throws Exception;

   public void shutdown() {
      if (this.localChannel != null && this.localChannel.channel().isOpen()) {
         try {
            this.localChannel.channel().close().sync();
            this.localChannel = null;
         } catch (Exception var2) {
            var2.printStackTrace();
         }
      } else if (this.localChannel != null) {
         this.localChannel = null;
      }
   }

   @Generated
   public SocketAddress getServerSocketAddress() {
      return this.serverSocketAddress;
   }
}
