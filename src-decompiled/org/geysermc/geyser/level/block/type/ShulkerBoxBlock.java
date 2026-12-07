package org.geysermc.geyser.level.block.type;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.BlockEntityUtils;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

public class ShulkerBoxBlock extends Block {
   public ShulkerBoxBlock(String javaIdentifier, Block.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public void updateBlock(GeyserSession session, BlockState state, Vector3i position) {
      super.updateBlock(session, state, position);
      NbtMap tag = BlockEntityUtils.getBlockEntityTranslator(BlockEntityType.SHULKER_BOX)
         .getBlockEntityTag(session, BlockEntityType.SHULKER_BOX, position.getX(), position.getY(), position.getZ(), null, state);
      BlockEntityUtils.updateBlockEntity(session, tag, position);
   }
}
