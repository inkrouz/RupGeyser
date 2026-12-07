package org.geysermc.geyser.translator.protocol.java.level.border;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldBorder;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.border.ClientboundSetBorderWarningDelayPacket;

@Translator(
   packet = ClientboundSetBorderWarningDelayPacket.class
)
public class JavaSetBorderWarningDelayTranslator extends PacketTranslator<ClientboundSetBorderWarningDelayPacket> {
   public void translate(GeyserSession session, ClientboundSetBorderWarningDelayPacket packet) {
      WorldBorder worldBorder = session.getWorldBorder();
      worldBorder.setWarningDelay(packet.getWarningDelay());
      worldBorder.update();
   }
}
