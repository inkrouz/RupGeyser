package org.geysermc.geyser.item.custom.impl;

import org.checkerframework.common.value.qual.IntRange;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaUseEffects;

public record JavaUseEffectsImpl(@IntRange(from = 0L,to = 1L) float speedMultiplier) implements JavaUseEffects {
   public static class Builder implements JavaUseEffects.Builder {
      private float speedMultiplier = 0.2F;

      public JavaUseEffectsImpl.Builder speedMultiplier(@IntRange(from = 0L,to = 1L) float speedMultiplier) {
         if (!(speedMultiplier < 0.0F) && !(speedMultiplier > 1.0F)) {
            this.speedMultiplier = speedMultiplier;
            return this;
         } else {
            throw new IllegalArgumentException("speed multiplier must be between 0 and 1 (inclusive)");
         }
      }

      @Override
      public JavaUseEffects build() {
         return new JavaUseEffectsImpl(this.speedMultiplier);
      }
   }
}
