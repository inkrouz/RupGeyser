package org.geysermc.geyser.registry.populator.conversion;

import org.cloudburstmc.nbt.NbtMap;

public class ICanHasStates extends ConversionHelper {
   public static NbtMap convertBlock(NbtMap tag) {
      String name = tag.getString("name");
      if (name.contains("_stairs")) {
         return removeStates(tag, "minecraft:corner", new String[0]);
      } else {
         return (!name.contains("_fence") || name.contains("_fence_gate"))
               && !name.contains("glass_pane")
               && !name.contains("_bars")
               && !name.equals("minecraft:trip_wire")
            ? tag
            : removeStates(
               tag, "minecraft:connection_north", new String[]{"minecraft:connection_east", "minecraft:connection_south", "minecraft:connection_west"}
            );
      }
   }
}
