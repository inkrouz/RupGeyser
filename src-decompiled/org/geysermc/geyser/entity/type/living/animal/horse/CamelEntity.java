package org.geysermc.geyser.entity.type.living.animal.horse;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.vehicle.CamelVehicleComponent;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.entity.vehicle.VehicleComponent;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.Attribute;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.LongEntityMetadata;

public class CamelEntity extends AbstractHorseEntity implements ClientVehicle {
   public static final float SITTING_HEIGHT_DIFFERENCE = 1.43F;
   private final CamelVehicleComponent vehicleComponent = new CamelVehicleComponent(this);

   public CamelEntity(EntitySpawnContext context) {
      super(context);
      this.metadata.put(EntityDataTypes.CONTAINER_TYPE, (byte)ContainerType.HORSE.getId());
      this.setFlag(EntityFlag.TAMED, true);
   }

   @Override
   public void setHorseFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.EATING, (xd & 16) == 16);
      this.setFlag(EntityFlag.STANDING, (xd & 32) == 32);
      int horseFlags = 0;
      horseFlags = (xd & 64) == 64 ? horseFlags | 128 : horseFlags;
      horseFlags = (xd & 16) == 16 && (xd & 64) != 64 ? horseFlags | 32 : horseFlags;
      this.metadata.put(EntityDataTypes.HORSE_FLAGS, horseFlags);
      if ((xd & 64) == 64) {
         EntityEventPacket entityEventPacket = new EntityEventPacket();
         entityEventPacket.setRuntimeEntityId(this.geyserId);
         entityEventPacket.setType(EntityEventType.EATING_ITEM);
         entityEventPacket.setData(this.session.getItemMappings().getStoredItems().wheat().getBedrockDefinition().getRuntimeId() << 16);
         this.session.sendUpstreamPacket(entityEventPacket);
      }
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.CAMEL_FOOD;
   }

   @Override
   public void setPose(Pose pose) {
      this.setFlag(EntityFlag.SITTING, pose == Pose.SITTING);
      super.setPose(pose);
   }

   @Override
   protected void setDimensionsFromPose(Pose pose) {
      if (pose == Pose.SITTING) {
         this.setBoundingBoxHeight(this.javaDefinition.height() - 1.43F);
         this.setBoundingBoxWidth(this.javaDefinition.width());
      } else {
         super.setDimensionsFromPose(pose);
      }
   }

   public void setDashing(BooleanEntityMetadata entityMetadata) {
      if (entityMetadata.getPrimitiveValue()) {
         this.setFlag(EntityFlag.HAS_DASH_COOLDOWN, true);
         this.vehicleComponent.startDashCooldown();
      } else if (!this.shouldSimulateMovement()) {
         this.setFlag(EntityFlag.HAS_DASH_COOLDOWN, false);
      }
   }

   public void setLastPoseTick(LongEntityMetadata entityMetadata) {
      this.vehicleComponent.setLastPoseTick(entityMetadata.getPrimitiveValue());
   }

   @Override
   protected AttributeData calculateAttribute(Attribute javaAttribute, GeyserAttributeType type) {
      AttributeData attributeData = super.calculateAttribute(javaAttribute, type);
      if (javaAttribute.getType() == Builtin.JUMP_STRENGTH) {
         this.vehicleComponent.setHorseJumpStrength(attributeData.getValue());
      }

      return attributeData;
   }

   @Override
   public VehicleComponent<?> getVehicleComponent() {
      return this.vehicleComponent;
   }

   @Override
   public boolean shouldSimulateMovement() {
      return this.getFlag(EntityFlag.SADDLED) && !this.passengers.isEmpty() && this.passengers.getFirst() == this.session.getPlayerEntity();
   }

   @Override
   public float getVehicleSpeed() {
      float moveSpeed = this.vehicleComponent.getMoveSpeed();
      return !this.getFlag(EntityFlag.HAS_DASH_COOLDOWN) && this.session.getPlayerEntity().getFlag(EntityFlag.SPRINTING) ? moveSpeed + 0.1F : moveSpeed;
   }

   @Override
   public boolean canClimb() {
      return false;
   }
}
