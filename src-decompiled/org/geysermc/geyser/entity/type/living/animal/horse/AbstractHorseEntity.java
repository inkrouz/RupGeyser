package org.geysermc.geyser.entity.type.living.animal.horse;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.animal.AnimalEntity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.entity.vehicle.HorseVehicleComponent;
import org.geysermc.geyser.entity.vehicle.VehicleComponent;
import org.geysermc.geyser.input.InputLocksFlag;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.Attribute;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class AbstractHorseEntity extends AnimalEntity implements ClientVehicle {
   private final HorseVehicleComponent vehicleComponent = new HorseVehicleComponent(this);

   public AbstractHorseEntity(EntitySpawnContext context) {
      super(context);
      this.metadata.put(EntityDataTypes.CONTAINER_SIZE, this.getContainerBaseSize());
      this.setFlag(EntityFlag.WASD_CONTROLLED, true);
   }

   protected int getContainerBaseSize() {
      return 2;
   }

   @Override
   public void spawnEntity() {
      super.spawnEntity();
      UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
      attributesPacket.setRuntimeEntityId(this.geyserId);
      attributesPacket.getAttributes().add(GeyserAttributeType.HORSE_JUMP_STRENGTH.getAttribute(0.5F, 2.0F));
      this.session.sendUpstreamPacket(attributesPacket);
   }

   @Override
   public void updateSaddled(boolean saddled) {
      this.setFlag(EntityFlag.CAN_POWER_JUMP, saddled);
      super.updateSaddled(saddled);
      if (this.passengers.contains(this.session.getPlayerEntity())) {
         this.session.setLockInput(InputLocksFlag.JUMP, this.doesJumpDismount());
         this.session.updateInputLocks();
      }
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
   public boolean doesJumpDismount() {
      return !this.getFlag(EntityFlag.SADDLED);
   }

   public void setHorseFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      boolean tamed = (xd & 2) == 2;
      this.setFlag(EntityFlag.TAMED, tamed);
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

      this.metadata.put(EntityDataTypes.CONTAINER_TYPE, tamed ? (byte)ContainerType.HORSE.getId() : 0);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.HORSE_FOOD;
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.testHorseInteraction(hand, itemInHand);
   }

   @NonNull
   protected final InteractiveTag testHorseInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      boolean isBaby = this.isBaby();
      if (!isBaby) {
         if (this.getFlag(EntityFlag.TAMED) && this.session.isSneaking()) {
            return InteractiveTag.OPEN_CONTAINER;
         }

         if (!this.passengers.isEmpty()) {
            return super.testMobInteraction(hand, itemInHand);
         }
      }

      if (!itemInHand.isEmpty()) {
         if (this.canEat(itemInHand)) {
            return InteractiveTag.FEED;
         }

         if (this.testSaddle(itemInHand)) {
            return InteractiveTag.SADDLE;
         }

         if (!this.getFlag(EntityFlag.TAMED)) {
            return InteractiveTag.NONE;
         }

         if (this.testForChest(itemInHand)) {
            return InteractiveTag.ATTACH_CHEST;
         }

         if (this.additionalTestForInventoryOpen(itemInHand) || !isBaby && !this.getFlag(EntityFlag.SADDLED) && itemInHand.is(Items.SADDLE)) {
            return InteractiveTag.OPEN_CONTAINER;
         }
      }

      return isBaby ? super.testMobInteraction(hand, itemInHand) : InteractiveTag.MOUNT;
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.mobHorseInteract(hand, itemInHand);
   }

   @NonNull
   protected final InteractionResult mobHorseInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      boolean isBaby = this.isBaby();
      if (!isBaby) {
         if (this.getFlag(EntityFlag.TAMED) && this.session.isSneaking()) {
            return InteractionResult.SUCCESS;
         }

         if (!this.passengers.isEmpty()) {
            return super.mobInteract(hand, itemInHand);
         }
      }

      if (!itemInHand.isEmpty()) {
         if (this.canEat(itemInHand)) {
            if (isBaby) {
               this.playEntityEvent(EntityEventType.BABY_ANIMAL_FEED);
            }

            return InteractionResult.CONSUME;
         }

         if (this.testSaddle(itemInHand)) {
            return InteractionResult.SUCCESS;
         }

         if (!this.getFlag(EntityFlag.TAMED)) {
            return InteractionResult.SUCCESS;
         }

         if (this.testForChest(itemInHand)) {
            return InteractionResult.SUCCESS;
         }

         if (this.additionalTestForInventoryOpen(itemInHand) || !isBaby && !this.getFlag(EntityFlag.SADDLED) && itemInHand.is(Items.SADDLE)) {
            return InteractionResult.SUCCESS;
         }
      }

      return isBaby ? super.mobInteract(hand, itemInHand) : InteractionResult.SUCCESS;
   }

   protected boolean testSaddle(@NonNull GeyserItemStack itemInHand) {
      return this.isAlive() && !this.getFlag(EntityFlag.BABY) && this.getFlag(EntityFlag.TAMED);
   }

   protected boolean testForChest(@NonNull GeyserItemStack itemInHand) {
      return false;
   }

   protected boolean additionalTestForInventoryOpen(@NonNull GeyserItemStack itemInHand) {
      return itemInHand.asItem().javaIdentifier().endsWith("_horse_armor");
   }

   protected final InteractiveTag testUndeadHorseInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (!this.getFlag(EntityFlag.TAMED)) {
         return InteractiveTag.NONE;
      } else if (this.isBaby()) {
         return this.testHorseInteraction(hand, itemInHand);
      } else if (this.session.isSneaking()) {
         return InteractiveTag.OPEN_CONTAINER;
      } else if (!this.passengers.isEmpty()) {
         return this.testHorseInteraction(hand, itemInHand);
      } else if (itemInHand.is(Items.SADDLE)) {
         return InteractiveTag.OPEN_CONTAINER;
      } else {
         return this.testSaddle(itemInHand) ? InteractiveTag.SADDLE : InteractiveTag.RIDE_HORSE;
      }
   }

   protected final InteractionResult undeadHorseInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (!this.getFlag(EntityFlag.TAMED)) {
         return InteractionResult.PASS;
      } else if (this.isBaby()) {
         return this.mobHorseInteract(hand, itemInHand);
      } else if (this.session.isSneaking()) {
         return InteractionResult.SUCCESS;
      } else {
         return !this.passengers.isEmpty() ? this.mobHorseInteract(hand, itemInHand) : InteractionResult.SUCCESS;
      }
   }

   @Override
   protected boolean canUseSlot(EquipmentSlot slot) {
      return slot != EquipmentSlot.SADDLE ? super.canUseSlot(slot) : this.isAlive() && !this.isBaby() && this.getFlag(EntityFlag.TAMED);
   }

   @Override
   public VehicleComponent<?> getVehicleComponent() {
      return this.vehicleComponent;
   }

   @Override
   public Vector3f getRiddenInput(Vector2f input) {
      input = input.mul(0.5F, input.getY() < 0.0F ? 0.25F : 1.0F);
      return Vector3f.from((double)input.getX(), 0.0, (double)input.getY());
   }

   @Override
   public float getVehicleSpeed() {
      return this.vehicleComponent.getMoveSpeed();
   }

   @Override
   public boolean shouldSimulateMovement() {
      return this.getFlag(EntityFlag.SADDLED)
         && !this.passengers.isEmpty()
         && this.passengers.getFirst() == this.session.getPlayerEntity()
         && !this.session.isInClientPredictedVehicle();
   }
}
