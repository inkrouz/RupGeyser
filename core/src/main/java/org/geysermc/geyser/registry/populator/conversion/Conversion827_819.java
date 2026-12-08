package org.geysermc.geyser.registry.populator.conversion;

import org.cloudburstmc.nbt.NbtMap;

public class Conversion827_819 {
   public static NbtMap remapBlock(NbtMap nbtMap) {
      return nbtMap.getString("name").endsWith("copper_chest") ? ConversionHelper.withName(nbtMap, "chest") : nbtMap;
   }
}
