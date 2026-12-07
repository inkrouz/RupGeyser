package org.geysermc.geyser.network.java;

import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;

public class LocalServerChannelWrapper extends LocalServerChannel {
   protected LocalChannel newLocalChannel(LocalChannel peer) {
      if (peer instanceof LocalChannelWithRemoteAddress) {
         LocalChannelWrapper channel = new LocalChannelWrapper(this, peer);
         channel.wrapper().remoteAddress(((LocalChannelWithRemoteAddress)peer).spoofedRemoteAddress());
         return channel;
      } else {
         return super.newLocalChannel(peer);
      }
   }
}
