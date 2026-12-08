package org.geysermc.geyser.registry.populator.conversion;

import java.util.HashMap;
import java.util.Map;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;

public class GoldenDandelionConverter extends ConversionHelper {
   public static NbtMap convertBlock(NbtMap tag) {
      return tag.getString("name").equals("minecraft:golden_dandelion") ? withoutStates("minecraft:dandelion") : ChaosCubedConverter.convertBlock(tag);
   }

   public static Map<Item, Item> convertItem() {
      Map<Item, Item> itemMappings = new HashMap<>(ChaosCubedConverter.convertItem());
      itemMappings.put(Items.GOLDEN_DANDELION, Items.DANDELION);
      return itemMappings;
   }
}
