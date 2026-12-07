package org.geysermc.geyser.level.block;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.block.custom.nonvanilla.JavaBlockState;
import org.geysermc.geyser.api.block.custom.nonvanilla.JavaBoundingBox;

public class GeyserJavaBlockState implements JavaBlockState {
   String identifier;
   int javaId;
   int stateGroupId;
   float blockHardness;
   boolean waterlogged;
   JavaBoundingBox[] collision;
   boolean canBreakWithHand;
   String pistonBehavior;

   private GeyserJavaBlockState(GeyserJavaBlockState.Builder builder) {
      this.identifier = builder.identifier;
      this.javaId = builder.javaId;
      this.stateGroupId = builder.stateGroupId;
      this.blockHardness = builder.blockHardness;
      this.waterlogged = builder.waterlogged;
      this.collision = builder.collision;
      this.canBreakWithHand = builder.canBreakWithHand;
      this.pistonBehavior = builder.pistonBehavior;
   }

   @NonNull
   @Override
   public String identifier() {
      return this.identifier;
   }

   @NonNegative
   @Override
   public int javaId() {
      return this.javaId;
   }

   @NonNegative
   @Override
   public int stateGroupId() {
      return this.stateGroupId;
   }

   @NonNegative
   @Override
   public float blockHardness() {
      return this.blockHardness;
   }

   @Override
   public boolean waterlogged() {
      return this.waterlogged;
   }

   @Override
   public JavaBoundingBox[] collision() {
      return this.collision;
   }

   @Override
   public boolean canBreakWithHand() {
      return this.canBreakWithHand;
   }

   @Nullable
   @Override
   public String pickItem() {
      return null;
   }

   @Nullable
   @Override
   public String pistonBehavior() {
      return this.pistonBehavior;
   }

   @Override
   public boolean hasBlockEntity() {
      return false;
   }

   public static class Builder implements JavaBlockState.Builder {
      private String identifier;
      private int javaId;
      private int stateGroupId;
      private float blockHardness;
      private boolean waterlogged;
      private JavaBoundingBox[] collision;
      private boolean canBreakWithHand;
      private String pistonBehavior;

      public GeyserJavaBlockState.Builder identifier(@NonNull String identifier) {
         this.identifier = identifier;
         return this;
      }

      public GeyserJavaBlockState.Builder javaId(@NonNegative int javaId) {
         this.javaId = javaId;
         return this;
      }

      public GeyserJavaBlockState.Builder stateGroupId(@NonNegative int stateGroupId) {
         this.stateGroupId = stateGroupId;
         return this;
      }

      public GeyserJavaBlockState.Builder blockHardness(@NonNegative float blockHardness) {
         this.blockHardness = blockHardness;
         return this;
      }

      public GeyserJavaBlockState.Builder waterlogged(boolean waterlogged) {
         this.waterlogged = waterlogged;
         return this;
      }

      public GeyserJavaBlockState.Builder collision(JavaBoundingBox[] collision) {
         this.collision = collision;
         return this;
      }

      public GeyserJavaBlockState.Builder canBreakWithHand(boolean canBreakWithHand) {
         this.canBreakWithHand = canBreakWithHand;
         return this;
      }

      @Deprecated
      public GeyserJavaBlockState.Builder pickItem(@Nullable String pickItem) {
         return this;
      }

      public GeyserJavaBlockState.Builder pistonBehavior(@Nullable String pistonBehavior) {
         this.pistonBehavior = pistonBehavior;
         return this;
      }

      public GeyserJavaBlockState.Builder hasBlockEntity(boolean hasBlockEntity) {
         if (this.pistonBehavior == null && hasBlockEntity) {
            this.pistonBehavior = "BLOCK";
         }

         return this;
      }

      @Override
      public JavaBlockState build() {
         return new GeyserJavaBlockState(this);
      }
   }
}
