package org.geysermc.geyser.erosion;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import java.io.IOException;
import org.geysermc.erosion.packet.ErosionPacketSender;
import org.geysermc.erosion.packet.Packets;
import org.geysermc.erosion.packet.backendbound.BackendboundPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.PluginMessageUtils;

public record GeyserErosionPacketSender(GeyserSession session) implements ErosionPacketSender<BackendboundPacket> {
   public void sendPacket(BackendboundPacket packet) {
      ByteBuf buf = Unpooled.buffer();

      try {
         Packets.encode(buf, packet);
         byte[] bytes = new byte[buf.readableBytes()];
         buf.readBytes(bytes);
         PluginMessageUtils.sendMessage(this.session, "erosion:msg", bytes);
      } catch (IOException var7) {
         var7.printStackTrace();
      } finally {
         buf.release();
      }
   }

   @Override
   public void setChannel(Channel channel) {
   }
}
