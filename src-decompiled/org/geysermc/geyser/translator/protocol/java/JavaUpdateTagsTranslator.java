package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundUpdateTagsPacket;

@Translator(
   packet = ClientboundUpdateTagsPacket.class
)
public class JavaUpdateTagsTranslator extends PacketTranslator<ClientboundUpdateTagsPacket> {
   public void translate(GeyserSession session, ClientboundUpdateTagsPacket packet) {
      session.getTagCache().loadPacket(packet);
   }
}
