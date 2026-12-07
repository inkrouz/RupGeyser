package org.geysermc.geyser.level.block.type;

import java.util.Objects;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.geyser.inventory.LecternContainer;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.geyser.translator.level.block.entity.BedrockChunkWantsBlockEntityTag;
import org.geysermc.geyser.translator.level.block.entity.BlockEntityTranslator;

public class LecternBlock extends Block implements BedrockChunkWantsBlockEntityTag {
   public static final NbtMap EMPTY_BOOK = BedrockItemBuilder.createItemNbt("minecraft:writable_book", 1, 0).build();

   public LecternBlock(String javaIdentifier, Block.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public NbtMap createTag(GeyserSession session, Vector3i position, BlockState blockState) {
      return getBaseLecternTag(position, blockState.getValue(Properties.HAS_BOOK));
   }

   @Override
   public void updateBlock(GeyserSession session, BlockState state, Vector3i position) {
      if (session.getOpenInventory() instanceof LecternContainer container && Objects.equals(container.getHolderPosition(), position)) {
         return;
      }

      super.updateBlock(session, state, position);
   }

   public static NbtMap getBaseLecternTag(Vector3i position, boolean hasBook) {
      return hasBook ? createLecternTag(position, EMPTY_BOOK, 0, 0) : BlockEntityTranslator.getConstantBedrockTag("Lectern", position).build();
   }

   public static NbtMap createLecternTag(Vector3i position, NbtMap book, int page, int total) {
      NbtMapBuilder builder = BlockEntityTranslator.getConstantBedrockTag("Lectern", position);
      if (book != null) {
         builder.putCompound("book", book);
         builder.putByte("hasBook", (byte)1);
         builder.putInt("page", page);
         builder.putInt("totalPages", total);
      }

      return builder.build();
   }
}
