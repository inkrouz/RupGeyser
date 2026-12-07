package org.geysermc.geyser.translator.protocol.java.entity;

import java.util.Optional;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.packet.AnimateEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.SpawnParticleEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket.Action;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.LivingEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.DimensionUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Animation;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundAnimatePacket;

@Translator(
   packet = ClientboundAnimatePacket.class
)
public class JavaAnimateTranslator extends PacketTranslator<ClientboundAnimatePacket> {
   public void translate(GeyserSession session, ClientboundAnimatePacket packet) {
      Animation animation = packet.getAnimation();
      if (animation != null) {
         Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
         if (entity != null) {
            AnimatePacket animatePacket = new AnimatePacket();
            animatePacket.setRuntimeEntityId(entity.geyserId());
            switch (animation) {
               case SWING_ARM:
                  if (entity instanceof LivingEntity livingEntity && livingEntity.useArmSwingAttack()) {
                     EntityEventPacket entityEventPacket = new EntityEventPacket();
                     entityEventPacket.setRuntimeEntityId(entity.geyserId());
                     entityEventPacket.setType(EntityEventType.ATTACK_START);
                     session.sendUpstreamPacket(entityEventPacket);
                     return;
                  }

                  animatePacket.setAction(Action.SWING_ARM);
                  if (entity.getEntityId() == session.getPlayerEntity().getEntityId()) {
                     session.activateArmAnimationTicking();
                  }
                  break;
               case SWING_OFFHAND:
                  AnimateEntityPacket offHandPacket = new AnimateEntityPacket();
                  offHandPacket.setAnimation("animation.player.attack.rotations.offhand");
                  offHandPacket.setNextState("default");
                  offHandPacket.setBlendOutTime(0.0F);
                  offHandPacket.setStopExpression("query.any_animation_finished");
                  offHandPacket.setController("__runtime_controller");
                  offHandPacket.getRuntimeEntityIds().add(entity.geyserId());
                  session.sendUpstreamPacket(offHandPacket);
                  return;
               case CRITICAL_HIT:
                  animatePacket.setData(55.0F);
                  animatePacket.setAction(Action.CRITICAL_HIT);
                  break;
               case ENCHANTMENT_CRITICAL_HIT:
                  animatePacket.setData(15.0F);
                  animatePacket.setAction(Action.MAGIC_CRITICAL_HIT);
                  SpawnParticleEffectPacket stringPacket = new SpawnParticleEffectPacket();
                  stringPacket.setIdentifier("geyseropt:enchanted_hit_multiple");
                  stringPacket.setDimensionId(DimensionUtils.javaToBedrock(session));
                  stringPacket.setPosition(Vector3f.ZERO);
                  stringPacket.setUniqueEntityId(entity.geyserId());
                  stringPacket.setMolangVariablesJson(Optional.empty());
                  session.sendUpstreamPacket(stringPacket);
                  break;
               case LEAVE_BED:
                  session.getPlayerEntity().setPose(Pose.STANDING);
                  animatePacket.setAction(Action.WAKE_UP);
                  break;
               default:
                  session.getGeyser().getLogger().debug("Unhandled java animation: " + animation);
                  return;
            }

            session.sendUpstreamPacket(animatePacket);
         }
      }
   }
}
