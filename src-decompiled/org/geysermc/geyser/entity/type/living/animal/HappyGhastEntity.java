package org.geysermc.geyser.entity.type.living.animal;

import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.TrigMath;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.type.BooleanProperty;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.entity.vehicle.HappyGhastVehicleComponent;
import org.geysermc.geyser.entity.vehicle.VehicleComponent;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.AttributeUtils;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.Attribute;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class HappyGhastEntity extends AnimalEntity implements ClientVehicle {
   public static final float[] X_OFFSETS = new float[]{0.0F, -1.7F, 0.0F, 1.7F};
   public static final float[] Z_OFFSETS = new float[]{1.7F, 0.0F, -1.7F, 0.0F};
   public static final BooleanProperty CAN_MOVE_PROPERTY = new BooleanProperty(Identifier.of("can_move"), true);
   private final HappyGhastVehicleComponent vehicleComponent = new HappyGhastVehicleComponent(this, 0.0F);
   private boolean staysStill;

   public HappyGhastEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setFlag(EntityFlag.CAN_FLY, true);
      this.setFlag(EntityFlag.CAN_WALK, true);
      this.setFlag(EntityFlag.TAMED, true);
      this.setFlag(EntityFlag.BODY_ROTATION_ALWAYS_FOLLOWS_HEAD, true);
      this.setFlag(EntityFlag.COLLIDABLE, true);
      this.setFlag(EntityFlag.WASD_AIR_CONTROLLED, true);
      this.setFlag(EntityFlag.DOES_SERVER_AUTH_ONLY_DISMOUNT, true);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.HAPPY_GHAST_FOOD;
   }

   @Override
   protected float getBabySize() {
      return 0.2375F;
   }

   @Override
   protected float getAdultSize() {
      return 1.001F;
   }

   @Override
   public void setBaby(BooleanEntityMetadata entityMetadata) {
      super.setBaby(entityMetadata);
      this.setFlag(EntityFlag.COLLIDABLE, !entityMetadata.getPrimitiveValue());
   }

   public void setStaysStill(BooleanEntityMetadata entityMetadata) {
      this.staysStill = entityMetadata.getPrimitiveValue();
      CAN_MOVE_PROPERTY.apply(this.propertyManager, Boolean.valueOf(!entityMetadata.getPrimitiveValue()));
      this.updateBedrockEntityProperties();
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (this.isBaby()) {
         return super.testMobInteraction(hand, itemInHand);
      } else {
         if (!itemInHand.isEmpty()) {
            if (itemInHand.is(this.session, ItemTag.HARNESSES)) {
               if (this.getItemInSlot(EquipmentSlot.BODY).isEmpty()) {
                  return InteractiveTag.EQUIP_HARNESS;
               }
            } else if (itemInHand.is(Items.SHEARS) && this.canShearEquipment() && !this.session.isSneaking()) {
               return InteractiveTag.REMOVE_HARNESS;
            }
         }

         return !this.getItemInSlot(EquipmentSlot.BODY).isEmpty() && !this.session.isSneaking()
            ? InteractiveTag.RIDE_HORSE
            : super.testMobInteraction(hand, itemInHand);
      }
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (this.isBaby()) {
         return super.mobInteract(hand, itemInHand);
      } else {
         if (!itemInHand.isEmpty()) {
            if (itemInHand.is(this.session, ItemTag.HARNESSES)) {
               if (this.getItemInSlot(EquipmentSlot.BODY).isEmpty()) {
                  return InteractionResult.SUCCESS;
               }
            } else if (itemInHand.is(Items.SHEARS) && this.canShearEquipment() && !this.session.isSneaking()) {
               return InteractionResult.SUCCESS;
            }
         }

         return !this.getItemInSlot(EquipmentSlot.BODY).isEmpty() && !this.session.isSneaking()
            ? InteractionResult.SUCCESS
            : super.mobInteract(hand, itemInHand);
      }
   }

   @Override
   public VehicleComponent<?> getVehicleComponent() {
      return this.vehicleComponent;
   }

   @Override
   public Vector3f getRiddenInput(Vector2f input) {
      float x = input.getX();
      float y = 0.0F;
      float z = 0.0F;
      if (input.getY() != 0.0F) {
         float pitch = this.session.getPlayerEntity().getPitch();
         z = TrigMath.cos((double)pitch * (Math.PI / 180.0));
         y = -TrigMath.sin((double)pitch * (Math.PI / 180.0));
         if (input.getY() < 0.0F) {
            z *= -0.5F;
            y *= -0.5F;
         }
      }

      if (this.session.getInputCache().wasJumping()) {
         y += 0.5F;
      }

      return Vector3f.from(x, y, z).mul(3.9F * this.vehicleComponent.getFlyingSpeed());
   }

   @Override
   public float getVehicleSpeed() {
      return 0.0F;
   }

   @Override
   public boolean shouldSimulateMovement() {
      return this.hasBodyArmor() && !this.staysStill ? this.getFirstPassenger() instanceof SessionPlayerEntity : false;
   }

   private Entity getFirstPassenger() {
      return this.passengers.isEmpty() ? null : this.passengers.getFirst();
   }

   @Override
   protected void updateAttribute(Attribute javaAttribute, List<AttributeData> newAttributes) {
      super.updateAttribute(javaAttribute, newAttributes);
      if (javaAttribute.getType() instanceof Builtin type && type == Builtin.CAMERA_DISTANCE) {
         this.vehicleComponent.setCameraDistance((float)AttributeUtils.calculateValue(javaAttribute));
      }
   }

   @Override
   protected boolean canUseSlot(EquipmentSlot slot) {
      return slot != EquipmentSlot.BODY ? super.canUseSlot(slot) : this.isAlive() && !this.isBaby();
   }
}
