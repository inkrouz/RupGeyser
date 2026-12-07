package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundPingPacket;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundPongPacket;

@Translator(
   packet = ClientboundPingPacket.class
)
public class JavaPingTranslator extends PacketTranslator<ClientboundPingPacket> {
   public void translate(GeyserSession session, ClientboundPingPacket packet) {
      int id = packet.getId();
      if (!session.getGeyser().config().gameplay().forwardPlayerPing()) {
         session.sendDownstreamPacket(new ServerboundPongPacket(id));
      } else {
         session.sendNetworkLatencyStackPacket((long)id, true, () -> session.sendDownstreamPacket(new ServerboundPongPacket(id)));
      }
   }
}
