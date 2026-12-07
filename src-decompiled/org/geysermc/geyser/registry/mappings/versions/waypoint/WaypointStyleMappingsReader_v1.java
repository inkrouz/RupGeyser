package org.geysermc.geyser.registry.mappings.versions.waypoint;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.MappingsReader;
import org.geysermc.geyser.registry.mappings.util.MappingsUtil;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public class WaypointStyleMappingsReader_v1 implements MappingsReader<Identifier, CustomWaypointStyle> {
   @Override
   public void read(Path file, JsonObject mappings, BiConsumer<Identifier, CustomWaypointStyle> consumer) {
      mappings.entrySet()
         .forEach(
            entry -> {
               if (((JsonElement)entry.getValue()).isJsonObject()) {
                  try {
                     Identifier identifier = Identifier.of((String)entry.getKey());
                     consumer.accept(identifier, this.readStyle(((JsonElement)entry.getValue()).getAsJsonObject(), "waypoint style " + identifier));
                  } catch (IllegalArgumentException | InvalidCustomMappingsFileException var5) {
                     GeyserImpl.getInstance()
                        .getLogger()
                        .error("Error reading waypoint style " + (String)entry.getKey() + " in custom mappings file: " + file.toString(), var5);
                  }
               } else {
                  GeyserImpl.getInstance()
                     .getLogger()
                     .error("Waypoint style key " + (String)entry.getKey() + " in custom mappings file " + file.toString() + " was not an object!");
               }
            }
         );
   }

   private CustomWaypointStyle readStyle(JsonObject object, String... context) throws InvalidCustomMappingsFileException {
      int nearDistance = MappingsUtil.readOrDefault(object, "near_distance", NodeReader.NON_NEGATIVE_INT, 128, context);
      int fartDistance = MappingsUtil.readOrDefault(object, "far_distance", NodeReader.NON_NEGATIVE_INT, 332, context);
      List<Identifier> sprites = MappingsUtil.readArrayOrThrow(object, "sprites", NodeReader.IDENTIFIER, context);
      if (sprites.isEmpty()) {
         throw new InvalidCustomMappingsFileException("reading custom waypoint style", "must have at least 1 sprite", context);
      } else {
         CustomWaypointStyle.VanillaBuilder builder = CustomWaypointStyle.vanillaLike(nearDistance, fartDistance);
         sprites.forEach(builder::withTexture);
         return builder.build();
      }
   }
}
