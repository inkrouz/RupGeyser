package org.geysermc.geyser.item.components.resolvable;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.session.cache.registry.JavaRegistryProvider;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public interface ResolvableComponent<T> {
   DataComponentType<T> type();

   @Nullable
   T resolve(JavaRegistryProvider registries);

   default void resolve(JavaRegistryProvider registries, DataComponents map) {
      T value = this.resolve(registries);
      if (value != null) {
         map.put(this.type(), value);
      }
   }
}
