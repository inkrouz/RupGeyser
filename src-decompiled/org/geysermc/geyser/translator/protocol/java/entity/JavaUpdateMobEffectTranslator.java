package org.geysermc.geyser.translator.protocol.java.entity;

import java.util.Collections;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket.Event;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.level.EffectType;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.EntityEffectCache;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundUpdateMobEffectPacket;

@Translator(
   packet = ClientboundUpdateMobEffectPacket.class
)
public class JavaUpdateMobEffectTranslator extends PacketTranslator<ClientboundUpdateMobEffectPacket> {
   public void translate(GeyserSession session, ClientboundUpdateMobEffectPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         Event event = Event.ADD;
         if (entity == session.getPlayerEntity()) {
            EntityEffectCache cache = session.getEffectCache();
            if (cache.getEntityEffects().contains(packet.getEffect())) {
               event = Event.MODIFY;
            }

            cache.setEffect(packet.getEffect(), packet.getAmplifier());
         } else if (entity instanceof ClientVehicle clientVehicle) {
            clientVehicle.getVehicleComponent().setEffect(packet.getEffect(), packet.getAmplifier());
         }

         MobEffectPacket mobEffectPacket = new MobEffectPacket();
         mobEffectPacket.setAmplifier(packet.getAmplifier());
         mobEffectPacket.setDuration(packet.getDuration());
         mobEffectPacket.setEvent(event);
         mobEffectPacket.setRuntimeEntityId(entity.geyserId());
         mobEffectPacket.setParticles(packet.isShowParticles());
         mobEffectPacket.setAmbient(packet.isAmbient());
         mobEffectPacket.setEffectId(EffectType.fromJavaEffect(packet.getEffect()).getBedrockId());
         session.sendUpstreamPacket(mobEffectPacket);
         if (entity == session.getPlayerEntity()) {
            AttributeData attribute = switch (packet.getEffect()) {
               case ABSORPTION -> (AttributeData)session.getPlayerEntity().getAttributes().get(GeyserAttributeType.ABSORPTION);
               case SPEED -> (AttributeData)session.getPlayerEntity().getAttributes().get(GeyserAttributeType.MOVEMENT_SPEED);
               default -> null;
            };
            if (attribute == null) {
               return;
            }

            UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
            attributesPacket.setRuntimeEntityId(entity.geyserId());
            attributesPacket.setAttributes(Collections.singletonList(attribute));
            session.sendUpstreamPacket(attributesPacket);
         }
      }
   }
}
