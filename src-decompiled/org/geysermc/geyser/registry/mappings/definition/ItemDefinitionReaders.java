package org.geysermc.geyser.registry.mappings.definition;

import com.google.gson.JsonElement;
import java.util.function.BiConsumer;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.util.MappingsUtil;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public enum ItemDefinitionReaders {
   DEFINITION(new SingleDefinitionReader()),
   GROUP(new GroupDefinitionReader()),
   LEGACY(new LegacyDefinitionReader());

   private final ItemDefinitionReader reader;

   private ItemDefinitionReaders(ItemDefinitionReader reader) {
      this.reader = reader;
   }

   public static void readDefinition(
      JsonElement data, Identifier vanillaItem, Identifier parentModel, BiConsumer<Identifier, CustomItemDefinition> consumer, String... context
   ) throws InvalidCustomMappingsFileException {
      MappingsUtil.readOrDefault(data, "type", NodeReader.ITEM_DEFINITION_READER, DEFINITION, context)
         .reader
         .readDefinition(data, vanillaItem, parentModel, consumer);
   }
}
