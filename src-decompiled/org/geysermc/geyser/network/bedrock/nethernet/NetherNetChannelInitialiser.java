package org.geysermc.geyser.network.bedrock.nethernet;

import io.netty.channel.Channel;
import java.net.InetSocketAddress;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionStrategy;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.NoopCompression;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.SimpleCompressionStrategy;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec_v3;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.network.ConnectionRequests;
import org.geysermc.geyser.network.GeyserServerInitializer;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.network.bedrock.nethernet.codec.NetherNetFrameCodec;
import org.geysermc.geyser.network.bedrock.nethernet.codec.NetherNetPacketEncoder;
import org.geysermc.geyser.network.bedrock.nethernet.signaling.provider.GameOutcomeReporter;

public class NetherNetChannelInitialiser extends GeyserServerInitializer {
   private static final CompressionStrategy NOOP_STRATEGY = new SimpleCompressionStrategy(new NoopCompression());
   private final GameOutcomeReporter outcomes;

   public NetherNetChannelInitialiser(GeyserImpl geyser) {
      this(geyser, new GameOutcomeReporter());
   }

   public NetherNetChannelInitialiser(GeyserImpl geyser, GameOutcomeReporter outcomes) {
      super(geyser, "Geyser NetherNet player thread");
      this.outcomes = outcomes;
   }

   @Override
   protected void preInitChannel(Channel channel) {
      if (channel.remoteAddress() instanceof InetSocketAddress clientAddress && !ConnectionRequests.accept(this.geyser, clientAddress, null)) {
         channel.close();
         return;
      }

      channel.pipeline()
         .addLast("nethernet-frame-codec", NetherNetFrameCodec.INSTANCE)
         .addLast("compression-codec", new CompressionCodec(NOOP_STRATEGY, false));
   }

   @Override
   protected void initPacketCodec(Channel channel) {
      channel.pipeline().addLast("bedrock-packet-codec", new BedrockPacketCodec_v3());
   }

   @Override
   protected void postInitChannel(Channel channel) {
      channel.pipeline().replace("bedrock-batch-encoder", "nethernet-encoder", NetherNetPacketEncoder.INSTANCE);
      channel.pipeline()
         .addBefore("bedrock-peer", "nethernet-game-outcome", this.outcomes.observer(protocol -> GameProtocol.getBedrockCodec(protocol) != null));
   }

   @Override
   protected BedrockPeer createPeer(Channel channel) {
      return new NetherNetPeer(channel, (x$0, x$1) -> this.createSession(x$0, x$1));
   }
}
