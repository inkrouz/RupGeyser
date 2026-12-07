package org.geysermc.geyser.entity.type;

import lombok.Generated;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket.Action;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.vehicle.BoatVehicleComponent;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.entity.vehicle.VehicleComponent;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundPaddleBoatPacket;

public class BoatEntity extends Entity implements Tickable, Leashable, ClientVehicle {
   private static final String BUOYANCY_DATA = "{\"apply_gravity\":true,\"base_buoyancy\":1.0,\"big_wave_probability\":0.02999999932944775,\"big_wave_speed\":10.0,\"drag_down_on_buoyancy_removed\":0.0,\"liquid_blocks\":[\"minecraft:water\",\"minecraft:flowing_water\"],\"simulate_waves\":false}";
   private final BoatVehicleComponent vehicleComponent = new BoatVehicleComponent(this, 0.0F);
   private boolean isPaddlingLeft;
   private float paddleTimeLeft;
   private boolean isPaddlingRight;
   private float paddleTimeRight;
   private boolean doTick;
   protected final BoatEntity.BoatVariant variant;
   private long leashHolderBedrockId = -1L;
   private final float ROWING_SPEED = 0.04F;

   public BoatEntity(EntitySpawnContext context, BoatEntity.BoatVariant variant) {
      super(context);
      this.setYaw(this.yaw + 90.0F);
      this.setPitch(0.0F);
      this.setHeadYaw(this.headYaw + 90.0F);
      this.variant = variant;
      BoatEntity.BoatVariant sentVariant = variant == BoatEntity.BoatVariant.PALE_OAK && GameProtocol.isPreWinterDrop(this.session)
         ? BoatEntity.BoatVariant.BIRCH
         : variant;
      this.metadata.put(EntityDataTypes.VARIANT, sentVariant.ordinal());
      this.metadata.put(EntityDataTypes.IS_BUOYANT, true);
      this.metadata
         .put(
            EntityDataTypes.BUOYANCY_DATA,
            "{\"apply_gravity\":true,\"base_buoyancy\":1.0,\"big_wave_probability\":0.02999999932944775,\"big_wave_speed\":10.0,\"drag_down_on_buoyancy_removed\":0.0,\"liquid_blocks\":[\"minecraft:water\",\"minecraft:flowing_water\"],\"simulate_waves\":false}"
         );
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      if (GameProtocol.is1_21_70orHigher(this.session)) {
         this.setFlag(EntityFlag.COLLIDABLE, true);
      }
   }

   @Override
   public void moveAbsoluteRaw(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      this.setPosition(position);
      this.setYaw(yaw + 90.0F);
      this.setHeadYaw(yaw + 90.0F);
      this.setOnGround(isOnGround);
      MoveEntityAbsolutePacket moveEntityPacket = new MoveEntityAbsolutePacket();
      moveEntityPacket.setRuntimeEntityId(this.geyserId);
      moveEntityPacket.setPosition(this.bedrockPosition());
      moveEntityPacket.setRotation(this.bedrockRotation());
      moveEntityPacket.setOnGround(isOnGround);
      moveEntityPacket.setTeleported(teleported);
      this.session.sendUpstreamPacket(moveEntityPacket);
   }

   @Override
   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      super.moveRelativeRaw(relX, relY, relZ, yaw, 0.0F, yaw, isOnGround);
   }

   @Override
   public void updatePositionAndRotation(double moveX, double moveY, double moveZ, float yaw, float pitch, boolean isOnGround) {
      this.moveRelative(moveX, moveY, moveZ, yaw + 90.0F, 0.0F, 0.0F, isOnGround);
   }

   @Override
   public void updateRotation(float yaw, float pitch, boolean isOnGround) {
      this.moveRelativeRaw(0.0, 0.0, 0.0, yaw + 90.0F, 0.0F, 0.0F, isOnGround);
   }

   public void setPaddlingLeft(BooleanEntityMetadata entityMetadata) {
      this.isPaddlingLeft = entityMetadata.getPrimitiveValue();
      if (!this.isPaddlingLeft) {
         this.paddleTimeLeft = 0.0F;
         this.metadata.put(EntityDataTypes.ROW_TIME_LEFT, 0.0F);
      }
   }

   public void setPaddlingRight(BooleanEntityMetadata entityMetadata) {
      this.isPaddlingRight = entityMetadata.getPrimitiveValue();
      if (!this.isPaddlingRight) {
         this.paddleTimeRight = 0.0F;
         this.metadata.put(EntityDataTypes.ROW_TIME_RIGHT, 0.0F);
      }
   }

   @Override
   public void setLeashHolderBedrockId(long bedrockId) {
      this.leashHolderBedrockId = bedrockId;
      this.metadata.put(EntityDataTypes.LEASH_HOLDER, bedrockId);
   }

   @Override
   protected InteractiveTag testInteraction(Hand hand) {
      InteractiveTag tag = super.testInteraction(hand);
      if (tag != InteractiveTag.NONE) {
         return tag;
      } else if (this.session.isSneaking()) {
         return InteractiveTag.NONE;
      } else {
         return this.passengers.size() < 2 ? InteractiveTag.BOARD_BOAT : InteractiveTag.NONE;
      }
   }

   @Override
   public InteractionResult interact(Hand hand) {
      InteractionResult result = super.interact(hand);
      if (result != InteractionResult.PASS) {
         return result;
      } else {
         return this.session.isSneaking() ? InteractionResult.PASS : InteractionResult.SUCCESS;
      }
   }

   @Override
   public void tick() {
      if (this.session.getPlayerEntity().getVehicle() == this) {
         ServerboundPaddleBoatPacket steerPacket = new ServerboundPaddleBoatPacket(this.session.isSteeringLeft(), this.session.isSteeringRight());
         this.session.sendDownstreamGamePacket(steerPacket);
         if (this.session.isInClientPredictedVehicle()) {
            return;
         }
      }

      this.doTick = !this.doTick;
      if (this.doTick && !this.passengers.isEmpty()) {
         Entity rower = this.passengers.getFirst();
         if (rower != null) {
            boolean metadataRowing = GameProtocol.is1_21_80orHigher(this.session);
            if (this.isPaddlingLeft) {
               this.paddleTimeLeft += 0.04F;
               if (metadataRowing) {
                  this.metadata.put(EntityDataTypes.ROW_TIME_LEFT, this.paddleTimeLeft);
               } else {
                  this.sendAnimationPacket(this.session, rower, Action.ROW_LEFT, this.paddleTimeLeft);
               }
            }

            if (this.isPaddlingRight) {
               this.paddleTimeRight += 0.04F;
               if (metadataRowing) {
                  this.metadata.put(EntityDataTypes.ROW_TIME_RIGHT, this.paddleTimeRight);
               } else {
                  this.sendAnimationPacket(this.session, rower, Action.ROW_RIGHT, this.paddleTimeRight);
               }
            }

            if (metadataRowing && (this.isPaddlingLeft || this.isPaddlingRight)) {
               this.updateBedrockMetadata();
            }
         }
      }
   }

   private void sendAnimationPacket(GeyserSession session, Entity rower, Action action, float rowTime) {
      AnimatePacket packet = new AnimatePacket();
      packet.setRuntimeEntityId(rower.geyserId());
      packet.setAction(action);
      packet.setRowingTime(rowTime);
      session.sendUpstreamPacket(packet);
   }

   @Override
   public long leashHolderBedrockId() {
      return this.leashHolderBedrockId;
   }

   @Override
   public VehicleComponent<?> getVehicleComponent() {
      return this.vehicleComponent;
   }

   @Override
   public Vector3f getRiddenInput(Vector2f input) {
      return Vector3f.ZERO;
   }

   @Override
   public float getVehicleSpeed() {
      return 0.0F;
   }

   @Override
   public boolean shouldSimulateMovement() {
      return !this.session.isInClientPredictedVehicle() && !this.passengers.isEmpty() && this.session.getPlayerEntity() == this.passengers.getFirst();
   }

   @Generated
   public BoatEntity.BoatVariant getVariant() {
      return this.variant;
   }

   public static enum BoatVariant {
      OAK,
      SPRUCE,
      BIRCH,
      JUNGLE,
      ACACIA,
      DARK_OAK,
      MANGROVE,
      BAMBOO,
      CHERRY,
      PALE_OAK;
   }
}
