package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundMoveEntityRotPacket;

@Translator(
   packet = ClientboundMoveEntityRotPacket.class
)
public class JavaMoveEntityRotTranslator extends PacketTranslator<ClientboundMoveEntityRotPacket> {
   public void translate(GeyserSession session, ClientboundMoveEntityRotPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         entity.updateRotation(packet.getYaw(), packet.getPitch(), packet.isOnGround());
      }
   }
}
