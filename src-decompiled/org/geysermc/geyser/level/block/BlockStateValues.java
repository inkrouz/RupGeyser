package org.geysermc.geyser.level.block;

import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.PistonBlock;
import org.geysermc.geyser.level.physics.PistonBehavior;
import org.geysermc.geyser.registry.BlockRegistries;

public final class BlockStateValues {
   public static final int NUM_FLUID_LEVELS = 9;

   public static boolean isBlockSticky(BlockState state) {
      Block block = state.block();
      return block == Blocks.SLIME_BLOCK || block == Blocks.HONEY_BLOCK;
   }

   public static boolean isBlockAttached(BlockState stateA, BlockState stateB) {
      boolean aSticky = isBlockSticky(stateA);
      boolean bSticky = isBlockSticky(stateB);
      return aSticky && bSticky ? stateA.block() == stateB.block() : aSticky || bSticky;
   }

   public static boolean canPistonDestroyBlock(BlockState state) {
      return state.block().pushReaction() == PistonBehavior.DESTROY;
   }

   public static boolean canPistonMoveBlock(BlockState state, boolean isPushing) {
      Block block = state.block();
      if (block == Blocks.AIR) {
         return true;
      } else if (block == Blocks.OBSIDIAN || block == Blocks.CRYING_OBSIDIAN || block == Blocks.RESPAWN_ANCHOR || block == Blocks.REINFORCED_DEEPSLATE) {
         return false;
      } else if (block instanceof PistonBlock) {
         return !state.getValue(Properties.EXTENDED);
      } else if (block.destroyTime() == -1.0F) {
         return false;
      } else {
         return switch (block.pushReaction()) {
            case BLOCK, DESTROY -> false;
            case PUSH_ONLY -> isPushing;
            default -> !block.hasBlockEntity();
         };
      }
   }

   public static Fluid getFluid(int state) {
      BlockState blockState = BlockState.of(state);
      if (blockState.is(Blocks.WATER) || BlockRegistries.WATERLOGGED.get().get(state)) {
         return Fluid.WATER;
      } else {
         return blockState.is(Blocks.LAVA) ? Fluid.LAVA : Fluid.EMPTY;
      }
   }

   public static int getWaterLevel(int state) {
      BlockState blockState = BlockState.of(state);
      return !blockState.is(Blocks.WATER) ? -1 : blockState.getValue(Properties.LEVEL);
   }

   public static double getWaterHeight(int state) {
      int waterLevel = getWaterLevel(state);
      if (BlockRegistries.WATERLOGGED.get().get(state)) {
         waterLevel = 0;
      }

      if (waterLevel >= 0) {
         double waterHeight = 1.0 - (double)(waterLevel + 1) / 9.0;
         if (waterLevel >= 8) {
            waterHeight = 1.0;
         }

         return waterHeight;
      } else {
         return -1.0;
      }
   }

   public static int getLavaLevel(int state) {
      BlockState blockState = BlockState.of(state);
      return !blockState.is(Blocks.LAVA) ? -1 : blockState.getValue(Properties.LEVEL);
   }

   public static double getLavaHeight(int state) {
      int lavaLevel = getLavaLevel(state);
      if (lavaLevel >= 0) {
         double lavaHeight = 1.0 - (double)(lavaLevel + 1) / 9.0;
         if (lavaLevel >= 8) {
            lavaHeight = 1.0;
         }

         return lavaHeight;
      } else {
         return -1.0;
      }
   }

   public static float getSlipperiness(BlockState state) {
      Block block = state.block();
      if (block == Blocks.SLIME_BLOCK) {
         return 0.8F;
      } else if (block == Blocks.ICE || block == Blocks.PACKED_ICE) {
         return 0.98F;
      } else {
         return block == Blocks.BLUE_ICE ? 0.989F : 0.6F;
      }
   }

   private BlockStateValues() {
   }
}
