package org.geysermc.geyser.network.bedrock.nethernet.codec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.MessageToMessageCodec;
import java.util.List;
import org.cloudburstmc.protocol.bedrock.netty.BedrockBatchWrapper;

@Sharable
public class NetherNetFrameCodec extends MessageToMessageCodec<ByteBuf, BedrockBatchWrapper> {
   public static final String NAME = "nethernet-frame-codec";
   public static final NetherNetFrameCodec INSTANCE = new NetherNetFrameCodec();

   protected void encode(ChannelHandlerContext ctx, BedrockBatchWrapper msg, List<Object> out) {
      if (msg.getCompressed() == null) {
         throw new IllegalStateException("Bedrock batch was not compressed");
      } else {
         out.add(msg.getCompressed().retainedSlice());
      }
   }

   protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) {
      if (msg.isReadable()) {
         out.add(BedrockBatchWrapper.newInstance(msg.readRetainedSlice(msg.readableBytes()), null));
      }
   }
}
