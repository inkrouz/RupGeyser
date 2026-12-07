package org.geysermc.geyser.registry.mappings.components.readers;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.components.DataComponentReader;

public abstract class PrimitiveComponentReader<V> extends DataComponentReader<V> {
   protected PrimitiveComponentReader(ItemDataComponent<V> type) {
      super(type);
   }

   protected abstract V readValue(@NonNull JsonPrimitive primitive, String... context) throws InvalidCustomMappingsFileException;

   @Override
   protected V readDataComponent(@NonNull JsonElement element, String... context) throws InvalidCustomMappingsFileException {
      if (!element.isJsonPrimitive()) {
         throw new InvalidCustomMappingsFileException("reading component", "value must be a primitive", context);
      } else {
         return this.readValue((JsonPrimitive)element, context);
      }
   }
}
