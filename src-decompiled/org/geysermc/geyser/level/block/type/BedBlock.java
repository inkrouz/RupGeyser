package org.geysermc.geyser.level.block.type;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.level.block.entity.BedrockChunkWantsBlockEntityTag;
import org.geysermc.geyser.translator.level.block.entity.BlockEntityTranslator;

public class BedBlock extends Block implements BedrockChunkWantsBlockEntityTag {
   private final int dyeColor;

   public BedBlock(String javaIdentifier, int dyeColor, Block.Builder builder) {
      super(javaIdentifier, builder);
      this.dyeColor = dyeColor;
   }

   @Override
   public NbtMap createTag(GeyserSession session, Vector3i position, BlockState blockState) {
      return BlockEntityTranslator.getConstantBedrockTag("Bed", position).putByte("color", (byte)this.dyeColor).build();
   }
}
