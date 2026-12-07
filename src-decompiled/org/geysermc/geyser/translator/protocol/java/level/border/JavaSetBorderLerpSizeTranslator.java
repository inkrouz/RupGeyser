package org.geysermc.geyser.translator.protocol.java.level.border;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldBorder;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.border.ClientboundSetBorderLerpSizePacket;

@Translator(
   packet = ClientboundSetBorderLerpSizePacket.class
)
public class JavaSetBorderLerpSizeTranslator extends PacketTranslator<ClientboundSetBorderLerpSizePacket> {
   public void translate(GeyserSession session, ClientboundSetBorderLerpSizePacket packet) {
      WorldBorder worldBorder = session.getWorldBorder();
      if (packet.getLerpTime() > 0L && packet.getOldSize() != packet.getNewSize()) {
         worldBorder.createMoving(packet.getOldSize(), packet.getNewSize(), packet.getLerpTime());
      } else {
         worldBorder.createStatic(packet.getNewSize());
      }
   }
}
