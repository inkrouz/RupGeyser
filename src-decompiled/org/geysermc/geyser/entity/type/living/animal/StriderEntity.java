package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.Tickable;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.entity.vehicle.BoostableVehicleComponent;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.entity.vehicle.VehicleComponent;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class StriderEntity extends AnimalEntity implements Tickable, ClientVehicle {
   private final BoostableVehicleComponent<StriderEntity> vehicleComponent = new BoostableVehicleComponent<>(this, 1.0F);
   private boolean isCold = false;

   public StriderEntity(EntitySpawnContext context) {
      super(context);
      this.setFlag(EntityFlag.FIRE_IMMUNE, true);
      this.setFlag(EntityFlag.BREATHING, true);
   }

   public void setCold(BooleanEntityMetadata entityMetadata) {
      this.isCold = entityMetadata.getPrimitiveValue();
   }

   @Override
   public void updateBedrockMetadata() {
      if (this.getFlag(EntityFlag.RIDING)) {
         boolean parentShaking = false;
         if (this.vehicle instanceof StriderEntity) {
            parentShaking = this.vehicle.getFlag(EntityFlag.SHAKING);
         }

         this.setFlag(EntityFlag.BREATHING, !parentShaking);
         this.setFlag(EntityFlag.SHAKING, parentShaking);
      } else {
         this.setFlag(EntityFlag.BREATHING, !this.isCold);
         this.setFlag(EntityFlag.SHAKING, this.isShaking());
      }

      for (Entity passenger : this.passengers) {
         if (passenger != null) {
            passenger.updateBedrockMetadata();
         }
      }

      super.updateBedrockMetadata();
   }

   @Override
   protected boolean isShaking() {
      return this.isCold || super.isShaking();
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.STRIDER_FOOD;
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (!this.canEat(itemInHand) && this.getFlag(EntityFlag.SADDLED) && this.passengers.isEmpty() && !this.session.isSneaking()) {
         return InteractiveTag.RIDE_STRIDER;
      } else {
         InteractiveTag tag = super.testMobInteraction(hand, itemInHand);
         if (tag != InteractiveTag.NONE) {
            return tag;
         } else {
            return EntityUtils.attemptToSaddle(this, itemInHand).consumesAction() ? InteractiveTag.SADDLE : InteractiveTag.NONE;
         }
      }
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (!this.canEat(itemInHand) && this.getFlag(EntityFlag.SADDLED) && this.passengers.isEmpty() && !this.session.isSneaking()) {
         return InteractionResult.SUCCESS;
      } else {
         InteractionResult superResult = super.mobInteract(hand, itemInHand);
         return superResult.consumesAction() ? superResult : EntityUtils.attemptToSaddle(this, itemInHand);
      }
   }

   public void setBoost(IntEntityMetadata entityMetadata) {
      this.vehicleComponent.startBoost(entityMetadata.getPrimitiveValue());
   }

   @Override
   public void tick() {
      super.tick();
      PlayerEntity player = this.getPlayerPassenger();
      if (player != null) {
         if (player == this.session.getPlayerEntity()) {
            if (this.session.getPlayerInventory().isHolding(Items.WARPED_FUNGUS_ON_A_STICK)) {
               this.vehicleComponent.tickBoost();
            }
         } else if (player.isHolding(Items.WARPED_FUNGUS_ON_A_STICK)) {
            this.vehicleComponent.tickBoost();
         }
      }
   }

   @Override
   public VehicleComponent<?> getVehicleComponent() {
      return this.vehicleComponent;
   }

   @Override
   public Vector3f getRiddenInput(Vector2f input) {
      return Vector3f.UNIT_Z;
   }

   @Override
   public float getVehicleSpeed() {
      return this.vehicleComponent.getMoveSpeed() * (this.isCold ? 0.35F : 0.55F) * this.vehicleComponent.getBoostMultiplier();
   }

   @Nullable
   private PlayerEntity getPlayerPassenger() {
      if (this.getFlag(EntityFlag.SADDLED) && !this.passengers.isEmpty()) {
         Object var2 = this.passengers.getFirst();
         if (var2 instanceof PlayerEntity) {
            return (PlayerEntity)var2;
         }
      }

      return null;
   }

   @Override
   public boolean shouldSimulateMovement() {
      return this.getPlayerPassenger() == this.session.getPlayerEntity() && this.session.getPlayerInventory().isHolding(Items.WARPED_FUNGUS_ON_A_STICK);
   }

   @Override
   public boolean canWalkOnLava() {
      return true;
   }

   @Override
   protected boolean canUseSlot(EquipmentSlot slot) {
      return slot != EquipmentSlot.SADDLE ? super.canUseSlot(slot) : this.isAlive() && !this.isBaby();
   }
}
