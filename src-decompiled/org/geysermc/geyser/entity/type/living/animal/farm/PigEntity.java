package org.geysermc.geyser.entity.type.living.animal.farm;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Tickable;
import org.geysermc.geyser.entity.type.living.animal.TemperatureVariantAnimal;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.entity.vehicle.BoostableVehicleComponent;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.entity.vehicle.VehicleComponent;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class PigEntity extends TemperatureVariantAnimal implements Tickable, ClientVehicle {
   private final BoostableVehicleComponent<PigEntity> vehicleComponent = new BoostableVehicleComponent<>(this, 1.0F);

   public PigEntity(EntitySpawnContext context) {
      super(context);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.PIG_FOOD;
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (!this.canEat(itemInHand) && this.getFlag(EntityFlag.SADDLED) && this.passengers.isEmpty() && !this.session.isSneaking()) {
         return InteractiveTag.MOUNT;
      } else {
         InteractiveTag superTag = super.testMobInteraction(hand, itemInHand);
         if (superTag != InteractiveTag.NONE) {
            return superTag;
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
            if (this.session.getPlayerInventory().isHolding(Items.CARROT_ON_A_STICK)) {
               this.vehicleComponent.tickBoost();
            }
         } else if (player.isHolding(Items.CARROT_ON_A_STICK)) {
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
      return this.vehicleComponent.getMoveSpeed() * 0.225F * this.vehicleComponent.getBoostMultiplier();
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
      return this.getPlayerPassenger() == this.session.getPlayerEntity() && this.session.getPlayerInventory().isHolding(Items.CARROT_ON_A_STICK);
   }

   @Override
   public JavaRegistryKey<TemperatureVariantAnimal.BuiltInVariant> variantRegistry() {
      return JavaRegistries.PIG_VARIANT;
   }

   @Override
   protected boolean canUseSlot(EquipmentSlot slot) {
      return slot != EquipmentSlot.SADDLE ? super.canUseSlot(slot) : this.isAlive() && !this.isBaby();
   }
}
