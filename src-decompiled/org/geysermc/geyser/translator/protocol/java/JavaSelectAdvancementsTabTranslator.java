package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSelectAdvancementsTabPacket;

@Translator(
   packet = ClientboundSelectAdvancementsTabPacket.class
)
public class JavaSelectAdvancementsTabTranslator extends PacketTranslator<ClientboundSelectAdvancementsTabPacket> {
   public void translate(GeyserSession session, ClientboundSelectAdvancementsTabPacket packet) {
      session.getAdvancementsCache().setCurrentAdvancementCategoryId(packet.getTabId());
   }
}
