package org.geysermc.geyser.translator.protocol.java.level.border;

import org.cloudburstmc.math.vector.Vector2d;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldBorder;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.border.ClientboundInitializeBorderPacket;

@Translator(
   packet = ClientboundInitializeBorderPacket.class
)
public class JavaInitializeBorderTranslator extends PacketTranslator<ClientboundInitializeBorderPacket> {
   public void translate(GeyserSession session, ClientboundInitializeBorderPacket packet) {
      WorldBorder worldBorder = session.getWorldBorder();
      worldBorder.setCenter(Vector2d.from(packet.getNewCenterX(), packet.getNewCenterZ()));
      worldBorder.setAbsoluteMaxSize(packet.getNewAbsoluteMaxSize());
      worldBorder.setWarningBlocks(packet.getWarningBlocks());
      worldBorder.setWarningDelay(packet.getWarningTime());
      if (packet.getLerpTime() > 0L && packet.getOldSize() != packet.getNewSize()) {
         worldBorder.createMoving(packet.getOldSize(), packet.getNewSize(), packet.getLerpTime());
      } else {
         worldBorder.createStatic(packet.getNewSize());
      }
   }
}
