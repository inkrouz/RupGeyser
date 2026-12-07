package org.geysermc.geyser.entity.vehicle;

import lombok.Generated;
import org.cloudburstmc.math.TrigMath;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.type.living.animal.horse.AbstractHorseEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.SkeletonHorseEntity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;

public class HorseVehicleComponent extends VehicleComponent<AbstractHorseEntity> {
   private float horseJumpStrength = 0.7F;
   private int effectJumpBoost;
   private boolean allowStandSliding;

   public HorseVehicleComponent(AbstractHorseEntity vehicle) {
      super(vehicle, 1.5F);
   }

   @Override
   public void tickVehicle() {
      if (!this.vehicle.getFlag(EntityFlag.STANDING)) {
         this.allowStandSliding = false;
      }

      super.tickVehicle();
   }

   @Override
   protected Vector3f getInputVector(VehicleComponent<AbstractHorseEntity>.VehicleContext ctx, float speed, Vector3f input) {
      SessionPlayerEntity player = this.vehicle.getSession().getPlayerEntity();
      float jumpLeapStrength = (float)player.getVehicleJumpStrength();
      if (this.vehicle.isOnGround() && jumpLeapStrength == 0.0F && this.vehicle.getFlag(EntityFlag.STANDING) && !this.allowStandSliding) {
         return Vector3f.ZERO;
      } else {
         player.setVehicleJumpStrength(0);
         Vector3f inputVelocity = super.getInputVector(ctx, speed, input);
         if (this.vehicle.isOnGround() && jumpLeapStrength > 0.0F) {
            if (jumpLeapStrength >= 90.0F) {
               jumpLeapStrength = 1.0F;
            } else {
               jumpLeapStrength = 0.4F + 0.4F * jumpLeapStrength / 90.0F;
            }

            float jumpStrength = this.horseJumpStrength * this.getJumpVelocityMultiplier(ctx) + (float)this.effectJumpBoost * 0.1F;
            inputVelocity = Vector3f.from(inputVelocity.getX(), jumpStrength, inputVelocity.getZ());
            if ((double)input.getZ() > 0.0) {
               inputVelocity = inputVelocity.add(
                  (double)(-0.4F * TrigMath.sin((double)(this.vehicle.getYaw() * (float) (Math.PI / 180.0))) * jumpLeapStrength),
                  0.0,
                  (double)(0.4F * TrigMath.cos((double)(this.vehicle.getYaw() * (float) (Math.PI / 180.0))) * jumpLeapStrength)
               );
            }
         }

         return inputVelocity;
      }
   }

   @Override
   protected float getWaterSlowDown() {
      return this.vehicle instanceof SkeletonHorseEntity ? 0.96F : super.getWaterSlowDown();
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
      return this.vehicle.isBaby() ? 0.76F : 1.52F;
   }

   @Generated
   public void setHorseJumpStrength(final float horseJumpStrength) {
      this.horseJumpStrength = horseJumpStrength;
   }

   @Generated
   public void setAllowStandSliding(final boolean allowStandSliding) {
      this.allowStandSliding = allowStandSliding;
   }
}
