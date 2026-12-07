package org.geysermc.geyser.network.bedrock.raknet;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.ChannelHandler.Sharable;
import java.net.InetSocketAddress;
import lombok.Generated;
import org.cloudburstmc.netty.channel.raknet.RakPing;
import org.cloudburstmc.netty.channel.raknet.RakPong;
import org.cloudburstmc.netty.channel.raknet.RakServerChannel;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.geysermc.geyser.network.BedrockPingHandler;

@Sharable
public class RakPingHandler extends SimpleChannelInboundHandler<RakPing> {
   public static final String NAME = "rak-ping-handler";
   private final BedrockPingHandler pingResponder;

   protected void channelRead0(ChannelHandlerContext ctx, RakPing msg) {
      long guid = (Long)ctx.channel().config().getOption(RakChannelOption.RAK_GUID);
      InetSocketAddress address = msg.getSender();
      InetSocketAddress clientAddress = ((RakServerChannel)ctx.channel()).getClientAddress(address);
      RakPong pong = msg.reply(guid, this.pingResponder.onQuery(guid, clientAddress).toByteBuf());
      ctx.writeAndFlush(pong);
   }

   @Generated
   public RakPingHandler(final BedrockPingHandler pingResponder) {
      this.pingResponder = pingResponder;
   }
}
