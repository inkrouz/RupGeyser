package org.geysermc.geyser.registry.mappings.versions.skull;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomSkullsEvent;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.MappingsReader;
import org.geysermc.geyser.registry.mappings.util.MappingsUtil;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public class SkullMappingsReader_v1 implements MappingsReader<GeyserDefineCustomSkullsEvent.SkullTextureType, List<String>> {
   @Override
   public void read(Path file, JsonObject mappings, BiConsumer<GeyserDefineCustomSkullsEvent.SkullTextureType, List<String>> consumer) {
      mappings.entrySet()
         .forEach(
            entry -> {
               if (((JsonElement)entry.getValue()).isJsonArray()) {
                  try {
                     GeyserDefineCustomSkullsEvent.SkullTextureType textureType = MappingsUtil.readOrThrowKey(
                        (String)entry.getKey(), NodeReader.SKULL_TEXTURE_TYPE, "skull mappings"
                     );
                     List<String> textures = MappingsUtil.readArrayOrThrow(mappings, (String)entry.getKey(), NodeReader.NON_EMPTY_STRING, "skull mappings");
                     consumer.accept(textureType, textures);
                  } catch (IllegalArgumentException | InvalidCustomMappingsFileException var6) {
                     GeyserImpl.getInstance()
                        .getLogger()
                        .error("Error reading skull mappings for " + (String)entry.getKey() + " in custom mappings file: " + file.toString(), var6);
                  }
               } else {
                  GeyserImpl.getInstance()
                     .getLogger()
                     .error("Skull mappings key " + (String)entry.getKey() + " in custom mappings file " + file.toString() + " was not an array!");
               }
            }
         );
   }
}
