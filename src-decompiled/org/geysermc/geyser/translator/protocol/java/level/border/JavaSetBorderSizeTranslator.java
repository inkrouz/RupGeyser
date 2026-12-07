package org.geysermc.geyser.translator.protocol.java.level.border;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldBorder;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.border.ClientboundSetBorderSizePacket;

@Translator(
   packet = ClientboundSetBorderSizePacket.class
)
public class JavaSetBorderSizeTranslator extends PacketTranslator<ClientboundSetBorderSizePacket> {
   public void translate(GeyserSession session, ClientboundSetBorderSizePacket packet) {
      WorldBorder worldBorder = session.getWorldBorder();
      worldBorder.createStatic(packet.getSize());
   }
}
