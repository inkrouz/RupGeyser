package org.geysermc.geyser.level.block.type;

import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.physics.Direction;

public class FurnaceBlock extends Block {
   public FurnaceBlock(String javaIdentifier, Block.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   protected BlockState setDefaultState(BlockState firstState) {
      return firstState.withValue(Properties.HORIZONTAL_FACING, Direction.NORTH);
   }
}
