package org.geysermc.geyser.network.java;

import io.netty.channel.Channel;
import io.netty.channel.DefaultChannelPipeline;

public class DefaultChannelPipelinePublic extends DefaultChannelPipeline {
   public DefaultChannelPipelinePublic(Channel channel) {
      super(channel);
   }
}
