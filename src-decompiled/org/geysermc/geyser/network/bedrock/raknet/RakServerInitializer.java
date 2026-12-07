package org.geysermc.geyser.network.bedrock.raknet;

import io.netty.channel.Channel;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.network.GeyserServerInitializer;

public class RakServerInitializer extends GeyserServerInitializer {
   private final boolean rakCookiesEnabled;

   public RakServerInitializer(GeyserImpl geyser, boolean rakCookiesEnabled) {
      super(geyser, "Geyser player thread");
      this.rakCookiesEnabled = rakCookiesEnabled;
   }

   @Override
   protected void preInitChannel(Channel channel) throws Exception {
      if (!this.rakCookiesEnabled) {
         channel.setOption(RakChannelOption.RAK_PROTOCOL_VERSION, 11);
      }

      super.preInitChannel(channel);
   }
}
