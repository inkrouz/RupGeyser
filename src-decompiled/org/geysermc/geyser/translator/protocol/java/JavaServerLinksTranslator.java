package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundServerLinksPacket;

@Translator(
   packet = ClientboundServerLinksPacket.class
)
public class JavaServerLinksTranslator extends PacketTranslator<ClientboundServerLinksPacket> {
   public void translate(GeyserSession session, ClientboundServerLinksPacket packet) {
      session.setServerLinks(packet.getLinks());
   }
}
