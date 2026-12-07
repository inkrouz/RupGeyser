package org.geysermc.geyser.util;

import com.google.common.base.Charsets;
import java.nio.ByteBuffer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundCustomPayloadPacket;

public class PluginMessageUtils {
   private static final byte[] GEYSER_BRAND_DATA;

   public static byte[] getGeyserBrandData() {
      return GEYSER_BRAND_DATA;
   }

   public static void sendMessage(GeyserSession session, String channel, byte[] data) {
      session.sendDownstreamPacket(new ServerboundCustomPayloadPacket(Key.key(channel), data));
   }

   private static byte[] writeVarInt(int value) {
      byte[] data = new byte[getVarIntLength(value)];
      int index = 0;

      do {
         byte temp = (byte)(value & 127);
         value >>>= 7;
         if (value != 0) {
            temp = (byte)(temp | 128);
         }

         data[index] = temp;
         index++;
      } while (value != 0);

      return data;
   }

   private static int getVarIntLength(int number) {
      if ((number & -128) == 0) {
         return 1;
      } else if ((number & -16384) == 0) {
         return 2;
      } else if ((number & -2097152) == 0) {
         return 3;
      } else {
         return (number & -268435456) == 0 ? 4 : 5;
      }
   }

   static {
      byte[] data = "Geyser".getBytes(Charsets.UTF_8);
      GEYSER_BRAND_DATA = ByteBuffer.allocate(data.length + getVarIntLength(data.length)).put(writeVarInt(data.length)).put(data).array();
   }
}
