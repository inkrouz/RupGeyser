package org.geysermc.geyser.registry;

import java.util.Map;
import java.util.function.Supplier;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class MappedRegistry<K, V, M extends Map<K, V>> extends AbstractMappedRegistry<K, V, M> {
   protected <I> MappedRegistry(I input, RegistryLoader<I, M> registryLoader) {
      super(input, registryLoader);
   }

   public static <I, K, V, M extends Map<K, V>> MappedRegistry<K, V, M> create(RegistryLoader<I, M> registryLoader) {
      return new MappedRegistry<>(null, registryLoader);
   }

   public static <I, K, V, M extends Map<K, V>> MappedRegistry<K, V, M> create(I input, RegistryLoader<I, M> registryLoader) {
      return new MappedRegistry<>(input, registryLoader);
   }

   public static <I, K, V, M extends Map<K, V>> MappedRegistry<K, V, M> create(Supplier<RegistryLoader<I, M>> registryLoader) {
      return new MappedRegistry<>(null, registryLoader.get());
   }

   public static <I, K, V, M extends Map<K, V>> MappedRegistry<K, V, M> create(I input, Supplier<RegistryLoader<I, M>> registryLoader) {
      return new MappedRegistry<>(input, registryLoader.get());
   }
}
