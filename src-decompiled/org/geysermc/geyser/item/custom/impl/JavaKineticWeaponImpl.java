package org.geysermc.geyser.item.custom.impl;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaKineticWeapon;

public record JavaKineticWeaponImpl(@NonNegative int delayTicks, @Nullable JavaKineticWeapon.Condition dismountConditions) implements JavaKineticWeapon {
   public static class Builder implements JavaKineticWeapon.Builder {
      private int delayTicks = 0;
      private JavaKineticWeapon.Condition dismountConditions = null;

      public JavaKineticWeaponImpl.Builder delayTicks(int delayTicks) {
         if (delayTicks < 0) {
            throw new IllegalArgumentException("delay ticks must not be negative");
         } else {
            this.delayTicks = delayTicks;
            return this;
         }
      }

      public JavaKineticWeaponImpl.Builder dismountConditions(@Nullable JavaKineticWeapon.Condition dismountConditions) {
         this.dismountConditions = dismountConditions;
         return this;
      }

      @Override
      public JavaKineticWeapon build() {
         return new JavaKineticWeaponImpl(this.delayTicks, this.dismountConditions);
      }
   }

   public static record ConditionImpl(@NonNegative int maxDurationTicks, float minSpeed, float minRelativeSpeed) implements JavaKineticWeapon.Condition {
      public static class Builder implements JavaKineticWeapon.Condition.Builder {
         private final int maxDurationTicks;
         private float minSpeed = 0.0F;
         private float minRelativeSpeed = 0.0F;

         public Builder(int maxDurationTicks) {
            if (maxDurationTicks < 0) {
               throw new IllegalArgumentException("max duration ticks must not be negative");
            } else {
               this.maxDurationTicks = maxDurationTicks;
            }
         }

         public JavaKineticWeaponImpl.ConditionImpl.Builder minSpeed(float minSpeed) {
            this.minSpeed = minSpeed;
            return this;
         }

         public JavaKineticWeaponImpl.ConditionImpl.Builder minRelativeSpeed(float minRelativeSpeed) {
            this.minRelativeSpeed = minRelativeSpeed;
            return this;
         }

         @Override
         public JavaKineticWeapon.Condition build() {
            return new JavaKineticWeaponImpl.ConditionImpl(this.maxDurationTicks, this.minSpeed, this.minRelativeSpeed);
         }
      }
   }
}
