package org.geysermc.geyser.translator.protocol.java.level.border;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldBorder;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.border.ClientboundSetBorderWarningDistancePacket;

@Translator(
   packet = ClientboundSetBorderWarningDistancePacket.class
)
public class JavaSetBorderWarningDistanceTranslator extends PacketTranslator<ClientboundSetBorderWarningDistancePacket> {
   public void translate(GeyserSession session, ClientboundSetBorderWarningDistancePacket packet) {
      WorldBorder worldBorder = session.getWorldBorder();
      worldBorder.setWarningBlocks(packet.getWarningBlocks());
      worldBorder.update();
   }
}
