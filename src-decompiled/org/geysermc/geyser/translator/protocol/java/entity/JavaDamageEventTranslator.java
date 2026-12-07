package org.geysermc.geyser.translator.protocol.java.entity;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDamageCause;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.RegistryEntryContext;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundDamageEventPacket;

@Translator(
   packet = ClientboundDamageEventPacket.class
)
public class JavaDamageEventTranslator extends PacketTranslator<ClientboundDamageEventPacket> {
   public void translate(GeyserSession session, ClientboundDamageEventPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         EntityDamageCause cause = session.getRegistryCache().registry(JavaRegistries.DAMAGE_TYPE).byId(packet.getSourceTypeId());
         if (cause == null) {
            cause = EntityDamageCause.OVERRIDE;
         }

         EntityEventPacket entityEventPacket = new EntityEventPacket();
         entityEventPacket.setRuntimeEntityId(entity.geyserId());
         entityEventPacket.setType(EntityEventType.HURT);
         entityEventPacket.setData(cause.ordinal() - 1);
         session.sendUpstreamPacket(entityEventPacket);
      }
   }

   public static EntityDamageCause readDamageCause(RegistryEntryContext context) {
      String var1 = context.data().getString("effects");

      return switch (var1) {
         case "burning" -> EntityDamageCause.FIRE_TICK;
         case "drowning" -> EntityDamageCause.DROWNING;
         case "freezing" -> EntityDamageCause.FREEZING;
         case "poking" -> EntityDamageCause.CONTACT;
         default -> EntityDamageCause.OVERRIDE;
      };
   }
}
