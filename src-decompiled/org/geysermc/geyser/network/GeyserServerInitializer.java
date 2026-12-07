package org.geysermc.geyser.network;

import io.netty.channel.Channel;
import io.netty.channel.DefaultEventLoopGroup;
import io.netty.util.concurrent.DefaultThreadFactory;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.BedrockServerSession;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockServerInitializer;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.network.bedrock.GeyserBedrockPeer;
import org.geysermc.geyser.network.bedrock.InvalidPacketHandler;
import org.geysermc.geyser.network.bedrock.UpstreamPacketHandler;
import org.geysermc.geyser.session.GeyserSession;

public abstract class GeyserServerInitializer extends BedrockServerInitializer {
   protected final GeyserImpl geyser;
   private final DefaultEventLoopGroup eventLoopGroup;

   protected GeyserServerInitializer(GeyserImpl geyser, String playerThreadName) {
      this.geyser = geyser;
      this.eventLoopGroup = new DefaultEventLoopGroup(0, new DefaultThreadFactory(playerThreadName));
   }

   public void initSession(@NonNull BedrockServerSession bedrockServerSession) {
      try {
         bedrockServerSession.setLogging(this.geyser.config().debugMode());
         GeyserSession session = new GeyserSession(this.geyser, bedrockServerSession, this.eventLoopGroup.next());
         if (!bedrockServerSession.isSubClient()) {
            Channel channel = bedrockServerSession.getPeer().getChannel();
            channel.pipeline().addAfter("bedrock-peer", "rak-error-handler", new InvalidPacketHandler(session));
         }

         bedrockServerSession.setPacketHandler(new UpstreamPacketHandler(this.geyser, session));
      } catch (Throwable var4) {
         this.geyser.getLogger().error("Error occurred while initializing player!", var4);
         bedrockServerSession.disconnect(var4.getMessage());
      }
   }

   @Override
   protected BedrockPeer createPeer(Channel channel) {
      return new GeyserBedrockPeer(channel, (x$0, x$1) -> this.createSession(x$0, x$1));
   }

   @Generated
   public DefaultEventLoopGroup getEventLoopGroup() {
      return this.eventLoopGroup;
   }
}
