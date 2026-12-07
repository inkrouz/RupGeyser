package org.geysermc.geyser.registry.mappings.components.readers;

import com.google.gson.JsonElement;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.components.DataComponentReader;

public class UnitReader<V> extends DataComponentReader<V> {
   private final V instance;

   public UnitReader(ItemDataComponent<V> type, V instance) {
      super(type);
      this.instance = instance;
   }

   @Override
   protected V readDataComponent(@NonNull JsonElement element, String... context) throws InvalidCustomMappingsFileException {
      return this.instance;
   }
}
