package org.geysermc.geyser.entity.vehicle;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.type.living.animal.nautilus.AbstractNautilusEntity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.util.MathUtils;

public class NautilusVehicleComponent extends VehicleComponent<AbstractNautilusEntity> {
   private int dashCooldown;

   public NautilusVehicleComponent(AbstractNautilusEntity vehicle, float stepHeight, float defSpeed) {
      super(vehicle, stepHeight);
      this.moveSpeed = defSpeed;
   }

   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   @Override
   public void tickVehicle() {
      this.vehicle.setFlag(EntityFlag.HAS_DASH_COOLDOWN, this.dashCooldown > 0);
      this.vehicle.updateBedrockMetadata();
      super.tickVehicle();
      if (this.dashCooldown > 0) {
         this.dashCooldown--;
      }
   }

   @Override
   protected Vector3f getInputVector(VehicleComponent<AbstractNautilusEntity>.VehicleContext ctx, float speed, Vector3f input) {
      Vector3f inputVelocity = super.getInputVector(ctx, speed, input);
      SessionPlayerEntity player = this.vehicle.getSession().getPlayerEntity();
      float jumpStrength = (float)player.getVehicleJumpStrength();
      player.setVehicleJumpStrength(0);
      if (jumpStrength > 0.0F) {
         Vector3f viewVector = MathUtils.calculateViewVector(player.getPitch(), player.getYaw());
         float movementMultiplier = this.getVelocityMultiplier(ctx);
         float strength = (float)((double)movementMultiplier + this.movementEfficiency * (double)(1.0F - movementMultiplier));
         jumpStrength = jumpStrength >= 90.0F ? 1.0F : 0.4F + 0.4F * jumpStrength / 90.0F;
         inputVelocity = inputVelocity.add(viewVector.mul((this.isInWater() ? 1.2F : 0.5F) * jumpStrength * this.getMoveSpeed() * strength));
         this.setDashCooldown(40);
      }

      return inputVelocity;
   }

   @Override
   public void onDismount() {
      this.vehicle.setFlag(EntityFlag.HAS_DASH_COOLDOWN, false);
      this.vehicle.updateBedrockMetadata();
      super.onDismount();
   }

   @Override
   protected void updateRotation() {
      float yaw = this.vehicle.getYaw() + MathUtils.wrapDegrees(this.getRiddenRotation().getX() - this.vehicle.getYaw()) * 0.5F;
      this.vehicle.setYaw(yaw);
      this.vehicle.setHeadYaw(yaw);
   }

   @Override
   protected void waterMovement(VehicleComponent<AbstractNautilusEntity>.VehicleContext ctx, double height) {
      this.travel(ctx, this.vehicle.getVehicleSpeed());
      this.vehicle.setMotion(this.vehicle.getMotion().mul(0.9F));
   }

   public void setDashCooldown(int cooldown) {
      this.dashCooldown = this.dashCooldown == 0 ? cooldown : this.dashCooldown;
      this.vehicle.setFlag(EntityFlag.HAS_DASH_COOLDOWN, this.dashCooldown > 0);
      this.vehicle.updateBedrockMetadata();
   }
}
