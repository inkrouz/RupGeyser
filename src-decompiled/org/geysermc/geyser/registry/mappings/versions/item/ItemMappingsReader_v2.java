package org.geysermc.geyser.registry.mappings.versions.item;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.MappingsReader;
import org.geysermc.geyser.registry.mappings.definition.ItemDefinitionReaders;

public class ItemMappingsReader_v2 implements MappingsReader<Identifier, CustomItemDefinition> {
   @Override
   public void read(Path file, JsonObject mappings, BiConsumer<Identifier, CustomItemDefinition> consumer) {
      mappings.entrySet()
         .forEach(
            entry -> {
               if (entry.getValue() instanceof JsonArray array) {
                  array.forEach(
                     definition -> {
                        try {
                           Identifier vanillaItem = Identifier.of((String)entry.getKey());
                           ItemDefinitionReaders.readDefinition(
                              definition, vanillaItem, null, consumer, "item definition(s) for vanilla Java item " + vanillaItem
                           );
                        } catch (InvalidCustomMappingsFileException var5) {
                           GeyserImpl.getInstance()
                              .getLogger()
                              .error(
                                 "Error reading definition(s) for vanilla Java item " + (String)entry.getKey() + " in custom mappings file: " + file.toString(),
                                 var5
                              );
                        }
                     }
                  );
               } else {
                  GeyserImpl.getInstance().getLogger().error("Item definitions key " + (String)entry.getKey() + " was not an array!");
               }
            }
         );
   }
}
