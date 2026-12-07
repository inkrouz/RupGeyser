package org.geysermc.geyser.translator.level.block.entity;

import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

@BlockEntity(
   type = {BlockEntityType.END_GATEWAY}
)
public class EndGatewayBlockEntityTranslator extends BlockEntityTranslator {
   @Override
   public void translateTag(GeyserSession session, NbtMapBuilder bedrockNbt, NbtMap javaNbt, BlockState blockState) {
      bedrockNbt.putInt("Age", (int)javaNbt.getLong("Age"));
      IntList tagsList = new IntArrayList();
      NbtMap exitPortal = javaNbt.getCompound("ExitPortal");
      tagsList.add(exitPortal.getInt("X", 0));
      tagsList.add(exitPortal.getInt("Y", 0));
      tagsList.add(exitPortal.getInt("Z", 0));
      bedrockNbt.put("ExitPortal", new NbtList<>(NbtType.INT, tagsList));
   }
}
