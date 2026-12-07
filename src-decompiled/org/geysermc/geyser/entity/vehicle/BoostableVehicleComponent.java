package org.geysermc.geyser.entity.vehicle;

import org.cloudburstmc.math.TrigMath;
import org.geysermc.geyser.entity.type.LivingEntity;

public class BoostableVehicleComponent<T extends LivingEntity & ClientVehicle> extends VehicleComponent<T> {
   private int boostLength;
   private int boostTicks = 1;

   public BoostableVehicleComponent(T vehicle, float stepHeight) {
      super(vehicle, stepHeight);
   }

   public void startBoost(int boostLength) {
      this.boostLength = boostLength;
      this.boostTicks = 1;
   }

   public float getBoostMultiplier() {
      return this.isBoosting() ? 1.0F + 1.15F * TrigMath.sin((double)((float)this.boostTicks / (float)this.boostLength) * Math.PI) : 1.0F;
   }

   public boolean isBoosting() {
      return this.boostTicks <= this.boostLength;
   }

   public void tickBoost() {
      if (this.isBoosting()) {
         this.boostTicks++;
      }
   }
}
