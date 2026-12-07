package org.geysermc.geyser.registry;

import java.util.Map;
import java.util.function.Supplier;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class SimpleMappedRegistry<K, V> extends AbstractMappedRegistry<K, V, Map<K, V>> {
   protected <I> SimpleMappedRegistry(I input, RegistryLoader<I, Map<K, V>> registryLoader) {
      super(input, registryLoader);
   }

   public static <I, K, V> SimpleMappedRegistry<K, V> create(RegistryLoader<I, Map<K, V>> registryLoader) {
      return new SimpleMappedRegistry<>(null, registryLoader);
   }

   public static <I, K, V> SimpleMappedRegistry<K, V> create(I input, RegistryLoader<I, Map<K, V>> registryLoader) {
      return new SimpleMappedRegistry<>(input, registryLoader);
   }

   public static <I, K, V> SimpleMappedRegistry<K, V> create(Supplier<RegistryLoader<I, Map<K, V>>> registryLoader) {
      return new SimpleMappedRegistry<>(null, registryLoader.get());
   }

   public static <I, K, V> SimpleMappedRegistry<K, V> create(I input, Supplier<RegistryLoader<I, Map<K, V>>> registryLoader) {
      return new SimpleMappedRegistry<>(input, registryLoader.get());
   }
}
