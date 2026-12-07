package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundKeepAlivePacket;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundKeepAlivePacket;

@Translator(
   packet = ClientboundKeepAlivePacket.class
)
public class JavaKeepAliveTranslator extends PacketTranslator<ClientboundKeepAlivePacket> {
   public void translate(GeyserSession session, ClientboundKeepAlivePacket packet) {
      if (session.getGeyser().config().gameplay().forwardPlayerPing()) {
         long javaId = packet.getPingId();
         session.sendNetworkLatencyStackPacket(javaId, false, () -> session.sendDownstreamPacket(new ServerboundKeepAlivePacket(javaId)));
      }
   }
}
