package org.geysermc.geyser.api.item.custom.v2.component;

import java.util.Set;

public interface ItemDataComponentMap {
   <T> T get(ItemDataComponent<T> type);

   default <T> T getOrDefault(ItemDataComponent<T> type, T fallback) {
      T value = this.get(type);
      return value == null ? fallback : value;
   }

   Set<ItemDataComponent<?>> keySet();
}
