package org.geysermc.geyser.entity.vehicle;

import lombok.Generated;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.type.living.animal.horse.CamelEntity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;

public class CamelVehicleComponent extends VehicleComponent<CamelEntity> {
   private static final int STANDING_TICKS = 52;
   private static final int DASH_TICKS = 55;
   private float horseJumpStrength = 0.42F;
   private long lastPoseTick;
   private int dashTick;
   private int effectJumpBoost;

   public CamelVehicleComponent(CamelEntity vehicle) {
      super(vehicle, 1.5F);
   }

   public void startDashCooldown() {
      this.dashTick = this.vehicle.getSession().getTicks() + 55;
   }

   @Override
   public void tickVehicle() {
      if (this.dashTick != 0) {
         if (this.vehicle.getSession().getTicks() > this.dashTick) {
            this.vehicle.setFlag(EntityFlag.HAS_DASH_COOLDOWN, false);
            this.dashTick = 0;
         } else {
            this.vehicle.setFlag(EntityFlag.HAS_DASH_COOLDOWN, true);
         }
      }

      this.vehicle.setFlag(EntityFlag.CAN_DASH, this.vehicle.getFlag(EntityFlag.SADDLED) && !this.isStationary());
      this.vehicle.updateBedrockMetadata();
      super.tickVehicle();
   }

   @Override
   public void onDismount() {
      this.vehicle.setFlag(EntityFlag.HAS_DASH_COOLDOWN, false);
      this.vehicle.updateBedrockMetadata();
      super.onDismount();
   }

   @Override
   protected boolean travel(VehicleComponent<CamelEntity>.VehicleContext ctx, float speed) {
      if (this.vehicle.isOnGround() && this.isStationary()) {
         this.vehicle.setMotion(this.vehicle.getMotion().mul(0.0F, 1.0F, 0.0F));
      }

      return super.travel(ctx, speed);
   }

   @Override
   protected Vector3f getInputVector(VehicleComponent<CamelEntity>.VehicleContext ctx, float speed, Vector3f input) {
      if (this.isStationary()) {
         return Vector3f.ZERO;
      } else {
         SessionPlayerEntity player = this.vehicle.getSession().getPlayerEntity();
         Vector3f inputVelocity = super.getInputVector(ctx, speed, input);
         float jumpStrength = (float)player.getVehicleJumpStrength();
         player.setVehicleJumpStrength(0);
         if (this.vehicle.isOnGround() && jumpStrength > 0.0F) {
            if (jumpStrength >= 90.0F) {
               jumpStrength = 1.0F;
            } else {
               jumpStrength = 0.4F + 0.4F * jumpStrength / 90.0F;
            }

            return inputVelocity.add(
               Vector3f.createDirectionDeg(0.0F, -player.getYaw())
                  .mul(22.2222F * jumpStrength * this.moveSpeed * this.getVelocityMultiplier(ctx))
                  .up(1.4285F * jumpStrength * (this.horseJumpStrength * this.getJumpVelocityMultiplier(ctx) + (float)this.effectJumpBoost * 0.1F))
            );
         } else {
            return inputVelocity;
         }
      }
   }

   @Override
   protected Vector2f getRiddenRotation() {
      return this.isStationary() ? Vector2f.from(this.vehicle.getYaw(), this.vehicle.getPitch()) : super.getRiddenRotation();
   }

   private boolean isStationary() {
      return this.lastPoseTick < 0L || this.vehicle.getSession().getGameTicks() < this.lastPoseTick + 52L;
   }

   @Override
   public void setEffect(Effect effect, int effectAmplifier) {
      if (effect == Effect.JUMP_BOOST) {
         this.effectJumpBoost = effectAmplifier + 1;
      } else {
         super.setEffect(effect, effectAmplifier);
      }
   }

   @Override
   public void removeEffect(Effect effect) {
      if (effect == Effect.JUMP_BOOST) {
         this.effectJumpBoost = 0;
      } else {
         super.removeEffect(effect);
      }
   }

   @Override
   public boolean canFloatWhileRidden() {
      return true;
   }

   @Override
   public float getEyeHeight() {
      if (this.vehicle.getFlag(EntityFlag.STANDING)) {
         return this.vehicle.isBaby() ? 1.02375F : 2.275F;
      } else {
         return this.vehicle.isBaby() ? 0.38025F : 0.845F;
      }
   }

   @Generated
   public void setHorseJumpStrength(final float horseJumpStrength) {
      this.horseJumpStrength = horseJumpStrength;
   }

   @Generated
   public void setLastPoseTick(final long lastPoseTick) {
      this.lastPoseTick = lastPoseTick;
   }
}
