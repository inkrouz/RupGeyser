package org.geysermc.geyser.translator.level.block.entity;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

@BlockEntity(
   type = {BlockEntityType.BEACON}
)
public class BeaconBlockEntityTranslator extends BlockEntityTranslator {
   @Override
   public void translateTag(GeyserSession session, NbtMapBuilder bedrockNbt, NbtMap javaNbt, BlockState blockState) {
      int primary = javaNbt.getInt("primary");
      bedrockNbt.putInt("primary", primary == -1 ? 0 : primary);
      int secondary = javaNbt.getInt("secondary");
      bedrockNbt.putInt("secondary", secondary == -1 ? 0 : secondary);
   }
}
