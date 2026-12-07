package org.geysermc.geyser.level;

import java.util.Map;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.InvalidKeyException;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.registry.RegistryEntryContext;
import org.geysermc.geyser.util.DimensionUtils;
import org.geysermc.geyser.util.MinecraftKey;

public record JavaDimension(int minY, int height, boolean piglinSafe, boolean ultrawarm, int bedrockId, boolean isNetherLike, @Nullable Key defaultClock) {
   private static final Map<Key, Key> COMMON_CLOCKS = Map.of(
      MinecraftKey.key("overworld"), MinecraftKey.key("overworld"), MinecraftKey.key("the_end"), MinecraftKey.key("the_end")
   );

   public static JavaDimension read(RegistryEntryContext entry) {
      NbtMap dimension = entry.data();
      int minY = dimension.getInt("min_y");
      int height = dimension.getInt("height");
      boolean piglinSafe = dimension.getBoolean("piglin_safe");
      boolean ultrawarm = dimension.getBoolean("ultrawarm");
      String clockId = dimension.getString("skybox");

      String skyboxId = switch (clockId) {
         case "none" -> "minecraft:the_nether";
         case "end" -> "minecraft:the_end";
         default -> "minecraft:overworld";
      };
      Key id = entry.id();
      boolean isNetherLike;
      int bedrockId;
      Key clockId;
      if ("minecraft".equals(id.namespace())) {
         String identifier = id.asString();
         bedrockId = DimensionUtils.javaToBedrock(identifier);
         isNetherLike = "minecraft:the_nether".equals(identifier);
         clockId = COMMON_CLOCKS.containsKey(id) ? id : MinecraftKey.key(skyboxId);
      } else {
         bedrockId = DimensionUtils.javaToBedrock(skyboxId);
         isNetherLike = "minecraft:the_nether".equals(skyboxId);
         clockId = MinecraftKey.key(skyboxId);
      }

      Key defaultClock;
      try {
         defaultClock = MinecraftKey.nullableKey(dimension.getString("default_clock", null));
      } catch (InvalidKeyException var13) {
         defaultClock = null;
      }

      if (defaultClock == null) {
         defaultClock = COMMON_CLOCKS.get(clockId);
      }

      if (minY % 16 != 0) {
         throw new RuntimeException("Minimum Y must be a multiple of 16!");
      } else if (height % 16 != 0) {
         throw new RuntimeException("Height must be a multiple of 16!");
      } else {
         return new JavaDimension(minY, height, piglinSafe, ultrawarm, bedrockId, isNetherLike, defaultClock);
      }
   }
}
