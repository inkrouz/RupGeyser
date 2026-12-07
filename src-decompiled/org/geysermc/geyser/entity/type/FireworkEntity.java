package org.geysermc.geyser.entity.type;

import java.util.OptionalInt;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.protocol.bedrock.data.MovementEffectType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.packet.MovementEffectPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class FireworkEntity extends ProjectileEntity {
   private boolean attachedToSession;
   private boolean attachedToEntity;
   private boolean shotAtAngle;

   public FireworkEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setShotAtAngle(BooleanEntityMetadata entityMetadata) {
      this.shotAtAngle = entityMetadata.getPrimitiveValue();
   }

   @Override
   public void tick() {
      if (!this.removedInVoid() && this.vehicle == null && !this.attachedToEntity) {
         if (!this.shotAtAngle) {
            this.setMotion(this.motion.mul(1.15F, 1.0F, 1.15F).add(0.0F, 0.04F, 0.0F));
         }

         float horizontalDistance = Vector2f.from(this.motion.getX(), this.motion.getZ()).length();
         float yaw = (float)Math.toDegrees(Math.atan2((double)this.motion.getX(), (double)this.motion.getZ()));
         float pitch = (float)Math.toDegrees(Math.atan2((double)this.motion.getY(), (double)horizontalDistance));
         this.moveAbsoluteImmediate(this.position.add(this.motion), yaw, pitch, yaw, false, false);
      }
   }

   public void setFireworkItem(EntityMetadata<ItemStack, ?> entityMetadata) {
      ItemStack item = entityMetadata.getValue();
      if (item != null) {
         DataComponents components = item.getDataComponentsPatch();
         if (components != null) {
            BedrockItemBuilder builder = new BedrockItemBuilder();
            TooltipOptions tooltip = TooltipOptions.fromComponents(components);
            Items.FIREWORK_ROCKET.translateComponentsToBedrock(this.session, components, tooltip, builder);
            this.metadata.put(EntityDataTypes.DISPLAY_FIREWORK, builder.build());
         }
      }
   }

   public void setPlayerGliding(EntityMetadata<OptionalInt, ?> entityMetadata) {
      this.session.getAttachedFireworkRockets().remove(this.geyserId);
      OptionalInt optional = entityMetadata.getValue();
      this.attachedToEntity = optional.isPresent();
      if (optional.isPresent() && optional.getAsInt() == this.session.getPlayerEntity().getEntityId()) {
         this.sendElytraBoost(1000000);
         this.attachedToSession = true;
         this.session.getAttachedFireworkRockets().add(this.geyserId());
      } else if (this.attachedToSession && this.session.getAttachedFireworkRockets().isEmpty()) {
         this.sendElytraBoost(0);
         this.attachedToSession = false;
      }
   }

   @Override
   public void despawnEntity() {
      this.session.getAttachedFireworkRockets().remove(this.geyserId);
      if (this.attachedToSession && this.session.getAttachedFireworkRockets().isEmpty()) {
         this.sendElytraBoost(0);
         this.attachedToSession = false;
      }

      super.despawnEntity();
   }

   private void sendElytraBoost(int duration) {
      MovementEffectPacket movementEffect = new MovementEffectPacket();
      movementEffect.setDuration(duration);
      movementEffect.setEffectType(MovementEffectType.GLIDE_BOOST);
      movementEffect.setEntityRuntimeId(this.session.getPlayerEntity().geyserId());
      movementEffect.setTick(this.session.getClientTicks());
      this.session.sendUpstreamPacket(movementEffect);
   }
}
