package org.geysermc.geyser.item.custom.impl;

import org.checkerframework.common.value.qual.IntRange;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaAttackRange;

public record JavaAttackRangeImpl(
   @IntRange(from = 0L,to = 64L) float minReach,
   @IntRange(from = 0L,to = 64L) float maxReach,
   @IntRange(from = 0L,to = 64L) float minCreativeReach,
   @IntRange(from = 0L,to = 64L) float maxCreativeReach,
   @IntRange(from = 0L,to = 1L) float hitboxMargin
) implements JavaAttackRange {
   public static class Builder implements JavaAttackRange.Builder {
      private float minReach = 0.0F;
      private float maxReach = 3.0F;
      private float minCreativeReach = 0.0F;
      private float maxCreativeReach = 5.0F;
      private float hitboxMargin = 0.3F;

      public JavaAttackRangeImpl.Builder minReach(@IntRange(from = 0L,to = 64L) float minReach) {
         this.minReach = validateReachArgument(minReach);
         return this;
      }

      public JavaAttackRangeImpl.Builder maxReach(@IntRange(from = 0L,to = 64L) float maxReach) {
         this.maxReach = validateReachArgument(maxReach);
         return this;
      }

      public JavaAttackRangeImpl.Builder minCreativeReach(@IntRange(from = 0L,to = 64L) float minCreativeReach) {
         this.minCreativeReach = validateReachArgument(minCreativeReach);
         return this;
      }

      public JavaAttackRangeImpl.Builder maxCreativeReach(@IntRange(from = 0L,to = 64L) float maxCreativeReach) {
         this.maxCreativeReach = validateReachArgument(maxCreativeReach);
         return this;
      }

      public JavaAttackRangeImpl.Builder hitboxMargin(@IntRange(from = 0L,to = 1L) float hitboxMargin) {
         if (!(hitboxMargin < 0.0F) && !(hitboxMargin > 1.0F)) {
            this.hitboxMargin = hitboxMargin;
            return this;
         } else {
            throw new IllegalArgumentException("hitbox margin must be between 0 and 1 (inclusive)");
         }
      }

      @Override
      public JavaAttackRange build() {
         return new JavaAttackRangeImpl(this.minReach, this.maxReach, this.minCreativeReach, this.maxCreativeReach, this.hitboxMargin);
      }

      private static float validateReachArgument(float reach) {
         if (!(reach < 0.0F) && !(reach > 64.0F)) {
            return reach;
         } else {
            throw new IllegalArgumentException("reach must be between 0 and 64 (inclusive)");
         }
      }
   }
}
