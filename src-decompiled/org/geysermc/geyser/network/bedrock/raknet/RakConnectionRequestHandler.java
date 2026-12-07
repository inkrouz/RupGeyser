package org.geysermc.geyser.network.bedrock.raknet;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.socket.DatagramPacket;
import java.net.InetSocketAddress;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.netty.channel.raknet.RakServerChannel;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.geysermc.geyser.network.RaknetServer;

@Sharable
public class RakConnectionRequestHandler extends ChannelInboundHandlerAdapter {
   public static final String NAME = "rak-connection-request-handler";
   private final RaknetServer server;

   public void channelRead(@NonNull ChannelHandlerContext ctx, @NonNull Object msg) {
      if (!(msg instanceof DatagramPacket packet)) {
         ctx.fireChannelRead(msg);
      } else {
         ByteBuf buf = (ByteBuf)packet.content();
         if (!buf.isReadable()) {
            buf.release();
         } else {
            boolean readableMagic = true;
            int startIndex = buf.readerIndex();

            try {
               int packetId = buf.readUnsignedByte();
               if (packetId == 5) {
                  ByteBuf magicBuf = (ByteBuf)ctx.channel().config().getOption(RakChannelOption.RAK_UNCONNECTED_MAGIC);
                  if (!buf.isReadable(magicBuf.readableBytes()) || !ByteBufUtil.equals(buf.readSlice(magicBuf.readableBytes()), magicBuf)) {
                     readableMagic = false;
                  }
               } else {
                  readableMagic = false;
               }
            } finally {
               buf.readerIndex(startIndex);
            }

            if (!readableMagic) {
               ctx.fireChannelRead(msg);
            } else {
               ByteBuf magicBuf = (ByteBuf)ctx.channel().config().getOption(RakChannelOption.RAK_UNCONNECTED_MAGIC);
               long guid = (Long)ctx.channel().config().getOption(RakChannelOption.RAK_GUID);
               InetSocketAddress address = (InetSocketAddress)packet.sender();
               InetSocketAddress clientAddress = ((RakServerChannel)ctx.channel()).getClientAddress(address);
               if (!this.server.onConnectionRequest(address, clientAddress)) {
                  this.sendConnectionBanned(ctx, address, magicBuf, guid);
               } else {
                  ctx.fireChannelRead(msg);
               }
            }
         }
      }
   }

   private void sendConnectionBanned(ChannelHandlerContext ctx, InetSocketAddress recipient, ByteBuf magicBuf, long guid) {
      ByteBuf buffer = ctx.alloc().ioBuffer(25, 25);
      buffer.writeByte(23);
      buffer.writeBytes(magicBuf, magicBuf.readerIndex(), magicBuf.readableBytes());
      buffer.writeLong(guid);
      ctx.writeAndFlush(new DatagramPacket(buffer, recipient));
   }

   @Generated
   public RakConnectionRequestHandler(final RaknetServer server) {
      this.server = server;
   }
}
