package org.geysermc.geyser.translator.level.block.entity;

import java.util.Arrays;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.item.parser.ItemStackParser;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

@BlockEntity(
   type = {BlockEntityType.SHELF}
)
public class ShelfBlockEntityTranslator extends BlockEntityTranslator {
   private static final int SLOT_COUNT = 3;

   @Override
   public void translateTag(GeyserSession session, NbtMapBuilder bedrockNbt, NbtMap javaNbt, BlockState blockState) {
      NbtMap[] items = new NbtMap[3];
      Arrays.fill(items, BedrockItemBuilder.EMPTY_ITEM);

      for (NbtMap stack : javaNbt.getList("Items", NbtType.COMPOUND)) {
         int slot = stack.getByte("Slot");
         if (slot >= 0 && slot < 3) {
            items[slot] = ItemStackParser.javaItemStackToBedrock(session, stack).build();
         }
      }

      bedrockNbt.putList("Items", NbtType.COMPOUND, Arrays.asList(items));
   }
}
