package org.geysermc.geyser.api.block.custom.nonvanilla;

import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.GeyserApi;
import org.jspecify.annotations.Nullable;

public interface JavaBlockState {
   String identifier();

   @NonNegative
   int javaId();

   @NonNegative
   int stateGroupId();

   @NonNegative
   float blockHardness();

   boolean waterlogged();

   JavaBoundingBox[] collision();

   boolean canBreakWithHand();

   @Deprecated
   @Nullable
   String pickItem();

   @Nullable
   String pistonBehavior();

   @Deprecated(
      forRemoval = true
   )
   boolean hasBlockEntity();

   static JavaBlockState.Builder builder() {
      return GeyserApi.api().provider(JavaBlockState.Builder.class);
   }

   public interface Builder {
      JavaBlockState.Builder identifier(String identifier);

      JavaBlockState.Builder javaId(@NonNegative int javaId);

      JavaBlockState.Builder stateGroupId(@NonNegative int stateGroupId);

      JavaBlockState.Builder blockHardness(@NonNegative float blockHardness);

      JavaBlockState.Builder waterlogged(boolean waterlogged);

      JavaBlockState.Builder collision(JavaBoundingBox[] collision);

      JavaBlockState.Builder canBreakWithHand(boolean canBreakWithHand);

      @Deprecated
      JavaBlockState.Builder pickItem(@Nullable String pickItem);

      JavaBlockState.Builder pistonBehavior(@Nullable String pistonBehavior);

      @Deprecated(
         forRemoval = true
      )
      JavaBlockState.Builder hasBlockEntity(boolean hasBlockEntity);

      JavaBlockState build();
   }
}
