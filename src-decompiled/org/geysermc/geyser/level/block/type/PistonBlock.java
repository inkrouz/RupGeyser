package org.geysermc.geyser.level.block.type;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.level.block.entity.BedrockChunkWantsBlockEntityTag;
import org.geysermc.geyser.translator.level.block.entity.PistonBlockEntity;

public class PistonBlock extends Block implements BedrockChunkWantsBlockEntityTag {
   public PistonBlock(String javaIdentifier, Block.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public NbtMap createTag(GeyserSession session, Vector3i position, BlockState blockState) {
      boolean extended = blockState.getValue(Properties.EXTENDED);
      boolean sticky = blockState.is(Blocks.STICKY_PISTON);
      return PistonBlockEntity.buildStaticPistonTag(position, extended, sticky);
   }
}
