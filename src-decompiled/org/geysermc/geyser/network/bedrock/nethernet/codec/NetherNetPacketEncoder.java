package org.geysermc.geyser.network.bedrock.nethernet.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.CompositeByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.MessageToMessageEncoder;
import java.util.List;
import org.cloudburstmc.protocol.bedrock.netty.BedrockBatchWrapper;
import org.cloudburstmc.protocol.bedrock.netty.BedrockPacketWrapper;
import org.cloudburstmc.protocol.common.util.VarInts;

@Sharable
public class NetherNetPacketEncoder extends MessageToMessageEncoder<BedrockPacketWrapper> {
   public static final String NAME = "nethernet-encoder";
   public static final NetherNetPacketEncoder INSTANCE = new NetherNetPacketEncoder();

   protected void encode(ChannelHandlerContext ctx, BedrockPacketWrapper packet, List<Object> out) {
      ByteBuf message = packet.getPacketBuffer();
      if (message == null) {
         throw new IllegalArgumentException("BedrockPacket is not encoded");
      } else {
         CompositeByteBuf buf = ctx.alloc().compositeDirectBuffer(2);
         BedrockBatchWrapper batch = BedrockBatchWrapper.newInstance();

         try {
            ByteBuf header = ctx.alloc().ioBuffer(5);
            VarInts.writeUnsignedInt(header, message.readableBytes());
            buf.addComponent(true, header);
            buf.addComponent(true, message.retain());
            batch.addPacket(packet.retain());
            batch.setUncompressed(buf.retain());
            out.add(batch.retain());
         } finally {
            buf.release();
            batch.release();
         }
      }
   }
}
