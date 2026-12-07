package org.geysermc.geyser.item.custom.impl;

import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaFoodProperties;

public record JavaFoodPropertiesImpl(int nutrition, float saturation, boolean canAlwaysEat) implements JavaFoodProperties {
   public static class Builder implements JavaFoodProperties.Builder {
      private int nutrition;
      private float saturation;
      private boolean canAlwaysEat;

      @Override
      public JavaFoodProperties.Builder nutrition(@NonNegative int nutrition) {
         if (nutrition < 0) {
            throw new IllegalArgumentException("nutrition cannot be negative");
         } else {
            this.nutrition = nutrition;
            return this;
         }
      }

      @Override
      public JavaFoodProperties.Builder saturation(@NonNegative float saturation) {
         if (saturation < 0.0F) {
            throw new IllegalArgumentException("saturation cannot be negative");
         } else {
            this.saturation = saturation;
            return this;
         }
      }

      @Override
      public JavaFoodProperties.Builder canAlwaysEat(boolean canAlwaysEat) {
         this.canAlwaysEat = canAlwaysEat;
         return this;
      }

      @Override
      public JavaFoodProperties build() {
         return new JavaFoodPropertiesImpl(this.nutrition, this.saturation, this.canAlwaysEat);
      }
   }
}
