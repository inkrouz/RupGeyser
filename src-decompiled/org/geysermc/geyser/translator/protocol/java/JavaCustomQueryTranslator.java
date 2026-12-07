package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.login.clientbound.ClientboundCustomQueryPacket;
import org.geysermc.mcprotocollib.protocol.packet.login.serverbound.ServerboundCustomQueryAnswerPacket;

@Translator(
   packet = ClientboundCustomQueryPacket.class
)
public class JavaCustomQueryTranslator extends PacketTranslator<ClientboundCustomQueryPacket> {
   public void translate(GeyserSession session, ClientboundCustomQueryPacket packet) {
      session.sendDownstreamLoginPacket(new ServerboundCustomQueryAnswerPacket(packet.getMessageId(), null));
   }
}
