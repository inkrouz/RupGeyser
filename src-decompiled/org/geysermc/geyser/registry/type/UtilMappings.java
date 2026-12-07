package org.geysermc.geyser.registry.type;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.loader.RegistryLoader;
import org.geysermc.geyser.util.MinecraftKey;

public record UtilMappings(List<Key> gameMasterBlocks, List<Key> dangerousBlockEntities, List<Key> dangerousEntities, List<Key> suspiciousEffectHolders) {
   private static final String INPUT = "mappings/util.json";
   private static UtilMappings loaded = null;

   private static UtilMappings get() {
      if (loaded == null) {
         try (InputStream utilInput = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow("mappings/util.json")) {
            JsonObject utilJson = new JsonParser().parse(new InputStreamReader(utilInput)).getAsJsonObject();
            List<Key> gameMasterBlocks = new ArrayList<>();
            List<Key> dangerousBlockEntities = new ArrayList<>();
            List<Key> dangerousEntities = new ArrayList<>();
            List<Key> suspiciousEffectHolders = new ArrayList<>();
            utilJson.get("game_master_blocks").getAsJsonArray().forEach(element -> gameMasterBlocks.add(MinecraftKey.key(element.getAsString())));
            utilJson.get("dangerous_block_entities").getAsJsonArray().forEach(element -> dangerousBlockEntities.add(MinecraftKey.key(element.getAsString())));
            utilJson.get("dangerous_entities").getAsJsonArray().forEach(element -> dangerousEntities.add(MinecraftKey.key(element.getAsString())));
            utilJson.get("suspicious_effect_holders").getAsJsonArray().forEach(element -> suspiciousEffectHolders.add(MinecraftKey.key(element.getAsString())));
            loaded = new UtilMappings(
               Collections.unmodifiableList(gameMasterBlocks),
               Collections.unmodifiableList(dangerousBlockEntities),
               Collections.unmodifiableList(dangerousEntities),
               Collections.unmodifiableList(suspiciousEffectHolders)
            );
         } catch (IOException var8) {
            throw new AssertionError("Failed to load mappings/util.json");
         }
      }

      return loaded;
   }

   public static class Loader<T> implements RegistryLoader<Function<UtilMappings, T>, T> {
      public T load(Function<UtilMappings, T> input) {
         return input.apply(UtilMappings.get());
      }
   }
}
