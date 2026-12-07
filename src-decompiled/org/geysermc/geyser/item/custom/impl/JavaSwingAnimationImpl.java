package org.geysermc.geyser.item.custom.impl;

import org.checkerframework.checker.index.qual.Positive;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaSwingAnimation;

public record JavaSwingAnimationImpl(@Positive int duration) implements JavaSwingAnimation {
   public static class Builder implements JavaSwingAnimation.Builder {
      private int duration = 6;

      public JavaSwingAnimationImpl.Builder duration(int duration) {
         if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive");
         } else {
            this.duration = duration;
            return this;
         }
      }

      @Override
      public JavaSwingAnimation build() {
         return new JavaSwingAnimationImpl(this.duration);
      }
   }
}
