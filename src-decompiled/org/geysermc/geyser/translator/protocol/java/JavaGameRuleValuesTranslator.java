package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundGameRuleValuesPacket;

@Translator(
   packet = ClientboundGameRuleValuesPacket.class
)
public class JavaGameRuleValuesTranslator extends PacketTranslator<ClientboundGameRuleValuesPacket> {
   public void translate(GeyserSession session, ClientboundGameRuleValuesPacket packet) {
      session.getGameRuleHandler().onGamerulesReceived(packet);
   }
}
