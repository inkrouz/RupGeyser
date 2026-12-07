package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.configuration.clientbound.ClientboundRegistryDataPacket;

@Translator(
   packet = ClientboundRegistryDataPacket.class
)
public class JavaRegistryDataTranslator extends PacketTranslator<ClientboundRegistryDataPacket> {
   public void translate(GeyserSession session, ClientboundRegistryDataPacket packet) {
      session.getRegistryCache().load(packet);
   }
}
