package org.geysermc.geyser.translator.protocol.java.level;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundTrackedWaypointPacket;

@Translator(
   packet = ClientboundTrackedWaypointPacket.class
)
public class JavaTrackedWaypointTranslator extends PacketTranslator<ClientboundTrackedWaypointPacket> {
   public void translate(GeyserSession session, ClientboundTrackedWaypointPacket packet) {
      session.getWaypointCache().handlePacket(packet);
   }
}
