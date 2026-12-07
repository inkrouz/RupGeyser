package org.geysermc.geyser.item.custom.impl;

import java.util.Objects;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaConsumable;

public record JavaConsumableImpl(float consumeSeconds, @NonNull JavaConsumable.Animation animation) implements JavaConsumable {
   public static class Builder implements JavaConsumable.Builder {
      private float consumeSeconds = 1.6F;
      private JavaConsumable.Animation animation = JavaConsumable.Animation.EAT;

      public JavaConsumableImpl.Builder consumeSeconds(@Positive float consumeSeconds) {
         if (consumeSeconds <= 0.0F) {
            throw new IllegalArgumentException("consume seconds must be above 0");
         } else {
            this.consumeSeconds = consumeSeconds;
            return this;
         }
      }

      public JavaConsumableImpl.Builder animation(@NonNull JavaConsumable.Animation animation) {
         Objects.requireNonNull(animation, "animation cannot be null");
         this.animation = animation;
         return this;
      }

      @Override
      public JavaConsumable build() {
         return new JavaConsumableImpl(this.consumeSeconds, this.animation);
      }
   }
}
