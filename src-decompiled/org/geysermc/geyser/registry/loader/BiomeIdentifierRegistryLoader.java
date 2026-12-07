package org.geysermc.geyser.registry.loader;

import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Map.Entry;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.geysermc.geyser.util.JsonUtils;

public class BiomeIdentifierRegistryLoader implements RegistryLoader<String, Object2IntMap<String>> {
   public Object2IntMap<String> load(String input) {
      Type biomeEntriesType = (new TypeToken<Map<String, BiomeIdentifierRegistryLoader.BiomeEntry>>() {
      }).getType();

      Map<String, BiomeIdentifierRegistryLoader.BiomeEntry> biomeEntries;
      try (InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow("mappings/biomes.json")) {
         biomeEntries = JsonUtils.fromJson(stream, biomeEntriesType);
      } catch (IOException var9) {
         throw new AssertionError("Unable to load Bedrock runtime biomes", var9);
      }

      Object2IntMap<String> biomes = new Object2IntOpenHashMap<>();

      for (Entry<String, BiomeIdentifierRegistryLoader.BiomeEntry> biome : biomeEntries.entrySet()) {
         biomes.put(biome.getKey(), biome.getValue().bedrockId);
      }

      return biomes;
   }

   private static class BiomeEntry {
      @SerializedName("bedrock_id")
      private int bedrockId;
   }
}
