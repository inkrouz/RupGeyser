package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundRemoveEntitiesPacket;

@Translator(
   packet = ClientboundRemoveEntitiesPacket.class
)
public class JavaRemoveEntitiesTranslator extends PacketTranslator<ClientboundRemoveEntitiesPacket> {
   public void translate(GeyserSession session, ClientboundRemoveEntitiesPacket packet) {
      for (int entityId : packet.getEntityIds()) {
         Entity entity = session.getEntityCache().getEntityByJavaId(entityId);
         if (entity != null) {
            session.getEntityCache().removeEntity(entity);
         }
      }
   }
}
