package org.geysermc.geyser.translator.protocol.java.entity;

import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.TakeItemEntityPacket;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.ExpOrbEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundTakeItemEntityPacket;

@Translator(
   packet = ClientboundTakeItemEntityPacket.class
)
public class JavaTakeItemEntityTranslator extends PacketTranslator<ClientboundTakeItemEntityPacket> {
   public void translate(GeyserSession session, ClientboundTakeItemEntityPacket packet) {
      Entity collectedEntity = session.getEntityCache().getEntityByJavaId(packet.getCollectedEntityId());
      if (collectedEntity != null) {
         Entity collectorEntity = session.getEntityCache().getEntityByJavaId(packet.getCollectorEntityId());
         if (collectorEntity != null) {
            if (collectedEntity instanceof ExpOrbEntity) {
               LevelEventPacket xpPacket = new LevelEventPacket();
               xpPacket.setType(LevelEvent.SOUND_EXPERIENCE_ORB_PICKUP);
               xpPacket.setPosition(collectedEntity.bedrockPosition());
               xpPacket.setData(0);
               session.sendUpstreamPacket(xpPacket);
            } else {
               TakeItemEntityPacket takeItemEntityPacket = new TakeItemEntityPacket();
               takeItemEntityPacket.setRuntimeEntityId(collectorEntity.geyserId());
               takeItemEntityPacket.setItemRuntimeEntityId(collectedEntity.geyserId());
               session.sendUpstreamPacket(takeItemEntityPacket);
            }
         }
      }
   }
}
