package org.geysermc.geyser.network.java;

import io.netty.channel.local.LocalChannel;
import java.net.SocketAddress;

public class LocalChannelWithRemoteAddress extends LocalChannel {
   private SocketAddress spoofedAddress;

   public SocketAddress spoofedRemoteAddress() {
      return this.spoofedAddress;
   }

   public void spoofedRemoteAddress(SocketAddress socketAddress) {
      this.spoofedAddress = socketAddress;
   }
}
