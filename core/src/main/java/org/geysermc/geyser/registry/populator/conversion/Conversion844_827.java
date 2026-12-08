package org.geysermc.geyser.registry.populator.conversion;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.registry.type.GeyserMappingItem;

public class Conversion844_827 {
   public static NbtMap remapBlock(NbtMap nbtMap) {
      String name = nbtMap.getString("name");
      if (name.equals("minecraft:iron_chain") || name.endsWith("copper_chain")) {
         return ConversionHelper.withName(nbtMap, "chain");
      } else if (name.endsWith("lightning_rod")) {
         NbtMapBuilder statesWithoutPoweredBit = nbtMap.getCompound("states").toBuilder();
         statesWithoutPoweredBit.remove("powered_bit");
         return nbtMap.toBuilder().putString("name", "minecraft:lightning_rod").putCompound("states", statesWithoutPoweredBit.build()).build();
      } else if (name.endsWith("_shelf") || name.endsWith("copper_golem_statue")) {
         return ConversionHelper.withoutStates("minecraft:unknown");
      } else if (name.equals("minecraft:copper_torch")) {
         return ConversionHelper.withName(nbtMap, "torch");
      } else if (name.endsWith("copper_bars")) {
         return ConversionHelper.withName(nbtMap, "iron_bars");
      } else {
         return name.endsWith("copper_lantern") ? ConversionHelper.withName(nbtMap, "lantern") : nbtMap;
      }
   }

   public static GeyserMappingItem remapItem(Item item, GeyserMappingItem mapping) {
      return item != Items.IRON_CHAIN && !item.javaIdentifier().toString().endsWith("copper_chain") ? mapping : mapping.withBedrockIdentifier("minecraft:chain");
   }
}
