package org.geysermc.geyser.level.block.type;

import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.physics.Direction;

public class WallSkullBlock extends SkullBlock {
   public WallSkullBlock(String javaIdentifier, SkullBlock.Type type, Block.Builder builder) {
      super(javaIdentifier, type, builder);
   }

   public static int getDegrees(BlockState state) {
      return getDegrees(state.getValue(Properties.HORIZONTAL_FACING));
   }

   public static int getDegrees(Direction direction) {
      return switch (direction) {
         case NORTH -> 180;
         case WEST -> 90;
         case EAST -> 270;
         case SOUTH -> 0;
         default -> throw new IllegalStateException();
      };
   }
}
