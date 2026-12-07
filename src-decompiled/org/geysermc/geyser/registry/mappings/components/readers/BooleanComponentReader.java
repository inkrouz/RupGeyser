package org.geysermc.geyser.registry.mappings.components.readers;

import com.google.gson.JsonPrimitive;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public class BooleanComponentReader extends PrimitiveComponentReader<Boolean> {
   public BooleanComponentReader(ItemDataComponent<Boolean> type) {
      super(type);
   }

   protected Boolean readValue(@NonNull JsonPrimitive primitive, String... context) throws InvalidCustomMappingsFileException {
      return NodeReader.BOOLEAN.read(primitive, "reading component", context);
   }
}
