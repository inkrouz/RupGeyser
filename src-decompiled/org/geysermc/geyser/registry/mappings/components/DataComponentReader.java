package org.geysermc.geyser.registry.mappings.components;

import com.google.gson.JsonElement;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;

public abstract class DataComponentReader<V> {
   private final ItemDataComponent<V> type;

   protected DataComponentReader(ItemDataComponent<V> type) {
      this.type = type;
   }

   protected abstract V readDataComponent(@NonNull JsonElement element, String... context) throws InvalidCustomMappingsFileException;

   void read(CustomItemDefinition.Builder builder, JsonElement element, String... context) throws InvalidCustomMappingsFileException {
      builder.component(this.type, this.readDataComponent(element, context));
   }

   @Generated
   ItemDataComponent<V> type() {
      return this.type;
   }
}
