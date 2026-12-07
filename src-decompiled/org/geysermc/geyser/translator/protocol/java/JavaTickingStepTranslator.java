package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundTickingStepPacket;

@Translator(
   packet = ClientboundTickingStepPacket.class
)
public class JavaTickingStepTranslator extends PacketTranslator<ClientboundTickingStepPacket> {
   public void translate(GeyserSession session, ClientboundTickingStepPacket packet) {
      session.setStepTicks(packet.getTickSteps());
   }
}
