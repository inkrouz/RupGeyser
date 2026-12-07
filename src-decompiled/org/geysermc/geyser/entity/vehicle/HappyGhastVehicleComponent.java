package org.geysermc.geyser.entity.vehicle;

import lombok.Generated;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.type.living.animal.HappyGhastEntity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.level.block.Fluid;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;

public class HappyGhastVehicleComponent extends VehicleComponent<HappyGhastEntity> {
   private float flyingSpeed = 0.05F;
   private float cameraDistance;

   public HappyGhastVehicleComponent(HappyGhastEntity vehicle, float stepHeight) {
      super(vehicle, stepHeight);
      this.moveSpeed = 0.05F;
      this.cameraDistance = 8.0F;
   }

   @Override
   protected void updateRotation() {
      float yaw = this.vehicle.getYaw() + MathUtils.wrapDegrees(this.getRiddenRotation().getX() - this.vehicle.getYaw()) * 0.08F;
      this.vehicle.setYaw(yaw);
      this.vehicle.setHeadYaw(yaw);
   }

   @Override
   public void onMount() {
      super.onMount();
      SessionPlayerEntity playerEntity = this.vehicle.getSession().getPlayerEntity();
      playerEntity.getMetadata().put(EntityDataTypes.SEAT_LOCK_RIDER_ROTATION, false);
      playerEntity.getMetadata().put(EntityDataTypes.SEAT_LOCK_RIDER_ROTATION_DEGREES, 181.0F);
      playerEntity.getMetadata().put(EntityDataTypes.SEAT_THIRD_PERSON_CAMERA_RADIUS, this.cameraDistance);
      playerEntity.getMetadata().put(EntityDataTypes.SEAT_CAMERA_RELAX_DISTANCE_SMOOTHING, this.cameraDistance * 0.75F);
      playerEntity.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte)0);
   }

   @Override
   public void onDismount() {
      super.onDismount();
      SessionPlayerEntity playerEntity = this.vehicle.getSession().getPlayerEntity();
      playerEntity.getMetadata().put(EntityDataTypes.SEAT_THIRD_PERSON_CAMERA_RADIUS, (float)Builtin.CAMERA_DISTANCE.getDef());
      playerEntity.getMetadata().put(EntityDataTypes.SEAT_CAMERA_RELAX_DISTANCE_SMOOTHING, this.cameraDistance * 0.75F);
      playerEntity.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte)0);
   }

   @Override
   public void tickVehicle() {
      if (this.vehicle.shouldSimulateMovement()) {
         VehicleComponent<HappyGhastEntity>.VehicleContext ctx = new VehicleComponent.VehicleContext();
         ctx.loadSurroundingBlocks();
         Fluid fluid = this.checkForFluid(ctx);

         float drag = switch (fluid) {
            case WATER -> 0.8F;
            case LAVA -> 0.5F;
            case EMPTY -> 0.91F;
         };
         this.travel(ctx, this.flyingSpeed * 5.0F / 3.0F);
         this.vehicle.setMotion(this.vehicle.getMotion().mul(drag));
      }
   }

   @Generated
   public void setFlyingSpeed(final float flyingSpeed) {
      this.flyingSpeed = flyingSpeed;
   }

   @Generated
   public void setCameraDistance(final float cameraDistance) {
      this.cameraDistance = cameraDistance;
   }

   @Generated
   public float getFlyingSpeed() {
      return this.flyingSpeed;
   }

   @Generated
   public float getCameraDistance() {
      return this.cameraDistance;
   }
}
