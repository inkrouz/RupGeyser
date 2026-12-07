package org.geysermc.geyser.translator.level.block.entity;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

@BlockEntity(
   type = {BlockEntityType.BRUSHABLE_BLOCK}
)
public class BrushableBlockEntityTranslator extends BlockEntityTranslator implements RequiresBlockState {
   @Override
   public void translateTag(GeyserSession session, NbtMapBuilder bedrockNbt, @Nullable NbtMap javaNbt, BlockState blockState) {
      if (javaNbt != null) {
         NbtMap itemTag = javaNbt.getCompound("item");
         if (!itemTag.isEmpty()) {
            byte hitDirection = javaNbt.getByte("hit_direction", (byte)-1);
            if (hitDirection != -1) {
               String id = itemTag.getString("id");
               if (!Items.AIR.javaIdentifier().equals(id)) {
                  ItemMapping mapping = session.getItemMappings().getMapping(id);
                  if (mapping != null) {
                     NbtMapBuilder itemBuilder = NbtMap.builder()
                        .putString("Name", mapping.getBedrockIdentifier())
                        .putByte("Count", (byte)itemTag.getInt("count"));
                     bedrockNbt.putCompound("item", itemBuilder.build());
                     bedrockNbt.putByte("brush_direction", hitDirection);
                     bedrockNbt.putInt("brush_count", blockState.getValue(Properties.DUSTED));
                     String identifier = session.getBlockMappings().getJavaToBedrockIdentifiers().get(blockState.block().javaId());
                     if (identifier == null) {
                        identifier = blockState.block().javaIdentifier().value();
                     }

                     bedrockNbt.putString("type", identifier);
                  }
               }
            }
         }
      }
   }
}
