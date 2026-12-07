package org.geysermc.geyser.translator.protocol.java.entity;

import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket.Event;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.level.EffectType;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundRemoveMobEffectPacket;

@Translator(
   packet = ClientboundRemoveMobEffectPacket.class
)
public class JavaRemoveMobEffectTranslator extends PacketTranslator<ClientboundRemoveMobEffectPacket> {
   public void translate(GeyserSession session, ClientboundRemoveMobEffectPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         if (entity == session.getPlayerEntity()) {
            session.getEffectCache().removeEffect(packet.getEffect());
         } else if (entity instanceof ClientVehicle clientVehicle) {
            clientVehicle.getVehicleComponent().removeEffect(packet.getEffect());
         }

         MobEffectPacket mobEffectPacket = new MobEffectPacket();
         mobEffectPacket.setEvent(Event.REMOVE);
         mobEffectPacket.setRuntimeEntityId(entity.geyserId());
         mobEffectPacket.setEffectId(EffectType.fromJavaEffect(packet.getEffect()).getBedrockId());
         session.sendUpstreamPacket(mobEffectPacket);
      }
   }
}
