package org.geysermc.geyser.item.type;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.geyser.translator.item.CustomItemTranslator;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.PotionContents;

public class ShulkerBoxItem extends BlockItem {
   public ShulkerBoxItem(Item.Builder builder, Block block, Block... otherBlocks) {
      super(builder, block, otherBlocks);
   }

   @Override
   public void translateComponentsToBedrock(
      @NonNull GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      super.translateComponentsToBedrock(session, components, tooltip, builder);
      List<Optional<ItemStack>> contents = components.get(DataComponentTypes.CONTAINER);
      if (contents != null && !contents.isEmpty()) {
         List<NbtMap> itemsList = new ArrayList<>();

         for (int slot = 0; slot < contents.size(); slot++) {
            Optional<ItemStack> optionalItem = contents.get(slot);
            if (!optionalItem.isEmpty() && optionalItem.get().getId() != Items.AIR_ID) {
               ItemStack item = optionalItem.get();
               ItemMapping boxMapping = session.getItemMappings().getMapping(item.getId());
               int bedrockData = boxMapping.getBedrockData();
               String bedrockIdentifier = boxMapping.getBedrockIdentifier();
               DataComponents boxComponents = item.getDataComponentsPatch();
               if (boxComponents != null) {
                  boxComponents = Objects.requireNonNull(GeyserItemStack.from(session, item).getAllComponents());
                  ItemDefinition customItemDefinition = CustomItemTranslator.getCustomItem(session, item.getAmount(), boxComponents, boxMapping);
                  if (customItemDefinition != null) {
                     bedrockIdentifier = customItemDefinition.getIdentifier();
                     bedrockData = 0;
                  } else if (boxMapping.getJavaItem() instanceof PotionItem || boxMapping.getJavaItem() instanceof ArrowItem) {
                     PotionContents potionContents = boxComponents.get(DataComponentTypes.POTION_CONTENTS);
                     if (potionContents != null) {
                        Potion potion = Potion.getByJavaId(potionContents.getPotionId());
                        if (potion != null) {
                           bedrockData = potion.getBedrockId();
                        }
                     }
                  }
               }

               NbtMapBuilder boxItemNbt = BedrockItemBuilder.createItemNbt(bedrockIdentifier, item.getAmount(), bedrockData);
               boxItemNbt.putByte("Slot", (byte)slot);
               boxItemNbt.putByte("WasPickedUp", (byte)0);
               if (boxComponents != null) {
                  String customName = ItemTranslator.getCustomName(session, boxComponents, boxMapping, '7', false, true);
                  if (customName != null) {
                     if (customName.contains("§")) {
                        customName = customName + "§r§7";
                     }

                     boxItemNbt.putCompound("tag", NbtMap.builder().putCompound("display", NbtMap.builder().putString("Name", customName).build()).build());
                  }
               }

               itemsList.add(boxItemNbt.build());
            }
         }

         builder.putList("Items", NbtType.COMPOUND, itemsList);
      }
   }
}
