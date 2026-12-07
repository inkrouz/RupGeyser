package org.geysermc.geyser.registry.mappings.components.readers;

import com.google.gson.JsonPrimitive;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public class IntComponentReader extends PrimitiveComponentReader<Integer> {
   private final int minimum;
   private final int maximum;

   public IntComponentReader(ItemDataComponent<Integer> type, int minimum, int maximum) {
      super(type);
      this.minimum = minimum;
      this.maximum = maximum;
   }

   public IntComponentReader(ItemDataComponent<Integer> type, int minimum) {
      this(type, minimum, Integer.MAX_VALUE);
   }

   protected Integer readValue(@NonNull JsonPrimitive primitive, String... context) throws InvalidCustomMappingsFileException {
      return NodeReader.boundedInt(this.minimum, this.maximum).read(primitive, "reading component", context);
   }
}
