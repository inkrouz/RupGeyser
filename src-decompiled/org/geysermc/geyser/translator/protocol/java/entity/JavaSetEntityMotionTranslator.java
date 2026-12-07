package org.geysermc.geyser.translator.protocol.java.entity;

import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.ItemEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.AbstractHorseEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundSetEntityMotionPacket;

@Translator(
   packet = ClientboundSetEntityMotionPacket.class
)
public class JavaSetEntityMotionTranslator extends PacketTranslator<ClientboundSetEntityMotionPacket> {
   public void translate(GeyserSession session, ClientboundSetEntityMotionPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         entity.setMotion(packet.getMovement().toFloat());
         if (entity != session.getPlayerEntity().getVehicle() || !(entity instanceof AbstractHorseEntity)) {
            if (!(entity instanceof ItemEntity)) {
               SetEntityMotionPacket entityMotionPacket = new SetEntityMotionPacket();
               entityMotionPacket.setRuntimeEntityId(entity.geyserId());
               entityMotionPacket.setMotion(entity.getMotion());
               session.sendUpstreamPacket(entityMotionPacket);
            }
         }
      }
   }
}
