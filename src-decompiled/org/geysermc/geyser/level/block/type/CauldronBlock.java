package org.geysermc.geyser.level.block.type;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.level.block.entity.BedrockChunkWantsBlockEntityTag;
import org.geysermc.geyser.translator.level.block.entity.BlockEntityTranslator;

public class CauldronBlock extends Block implements BedrockChunkWantsBlockEntityTag {
   public CauldronBlock(String javaIdentifier, Block.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public NbtMap createTag(GeyserSession session, Vector3i position, BlockState blockState) {
      return BlockEntityTranslator.getConstantBedrockTag("Cauldron", position.getX(), position.getY(), position.getZ())
         .putByte("isMovable", (byte)0)
         .putShort("PotionId", (short)-1)
         .putShort("PotionType", (short)-1)
         .putList("Items", NbtType.END, NbtList.EMPTY)
         .build();
   }
}
