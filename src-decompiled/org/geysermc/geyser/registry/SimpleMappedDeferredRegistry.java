package org.geysermc.geyser.registry;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class SimpleMappedDeferredRegistry<K, V> extends AbstractMappedDeferredRegistry<K, V, Map<K, V>, SimpleMappedRegistry<K, V>> {
   protected <I> SimpleMappedDeferredRegistry(
      Function<RegistryLoader<I, Map<K, V>>, SimpleMappedRegistry<K, V>> registryLoader, RegistryLoader<I, Map<K, V>> deferredLoader
   ) {
      super(registryLoader, deferredLoader);
   }

   protected <I> SimpleMappedDeferredRegistry(
      Function<RegistryLoader<I, Map<K, V>>, SimpleMappedRegistry<K, V>> registryLoader, Supplier<RegistryLoader<I, Map<K, V>>> deferredLoader
   ) {
      super(registryLoader, deferredLoader);
   }

   protected <I> SimpleMappedDeferredRegistry(
      I input, DeferredRegistry.RegistryInitializer<Map<K, V>, SimpleMappedRegistry<K, V>> registryInitializer, RegistryLoader<I, Map<K, V>> deferredLoader
   ) {
      super(input, registryInitializer, deferredLoader);
   }

   protected <I> SimpleMappedDeferredRegistry(
      I input,
      DeferredRegistry.RegistryInitializer<Map<K, V>, SimpleMappedRegistry<K, V>> registryInitializer,
      Supplier<RegistryLoader<I, Map<K, V>>> deferredLoader
   ) {
      super(input, registryInitializer, deferredLoader);
   }

   public static <I, K, V> SimpleMappedDeferredRegistry<K, V> create(
      Function<RegistryLoader<I, Map<K, V>>, SimpleMappedRegistry<K, V>> registryLoader, RegistryLoader<I, Map<K, V>> deferredLoader
   ) {
      return new SimpleMappedDeferredRegistry<>(registryLoader, deferredLoader);
   }

   public static <I, K, V> SimpleMappedDeferredRegistry<K, V> create(
      Function<RegistryLoader<I, Map<K, V>>, SimpleMappedRegistry<K, V>> registryLoader, Supplier<RegistryLoader<I, Map<K, V>>> deferredLoader
   ) {
      return new SimpleMappedDeferredRegistry<>(registryLoader, deferredLoader);
   }

   public static <I, K, V> SimpleMappedDeferredRegistry<K, V> create(
      I input, DeferredRegistry.RegistryInitializer<Map<K, V>, SimpleMappedRegistry<K, V>> registryInitializer, RegistryLoader<I, Map<K, V>> deferredLoader
   ) {
      return new SimpleMappedDeferredRegistry<>(input, registryInitializer, deferredLoader);
   }

   public static <I, K, V> SimpleMappedDeferredRegistry<K, V> create(
      I input,
      DeferredRegistry.RegistryInitializer<Map<K, V>, SimpleMappedRegistry<K, V>> registryInitializer,
      Supplier<RegistryLoader<I, Map<K, V>>> deferredLoader
   ) {
      return new SimpleMappedDeferredRegistry<>(input, registryInitializer, deferredLoader);
   }

   public static <I, K, V> SimpleMappedDeferredRegistry<K, V> create(I input, RegistryLoader<I, Map<K, V>> deferredLoader) {
      return create(input, SimpleMappedRegistry::create, deferredLoader);
   }

   public static <I, K, V> SimpleMappedDeferredRegistry<K, V> create(I input, Supplier<RegistryLoader<I, Map<K, V>>> deferredLoader) {
      return create(input, SimpleMappedRegistry::create, deferredLoader);
   }
}
