package org.geysermc.geyser.registry;

import java.util.function.Function;
import java.util.function.Supplier;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class SimpleDeferredRegistry<V> extends DeferredRegistry<V, SimpleRegistry<V>> {
   protected <I> SimpleDeferredRegistry(Function<RegistryLoader<I, V>, SimpleRegistry<V>> registryLoader, RegistryLoader<I, V> deferredLoader) {
      super(registryLoader, deferredLoader);
   }

   protected <I> SimpleDeferredRegistry(Function<RegistryLoader<I, V>, SimpleRegistry<V>> registryLoader, Supplier<RegistryLoader<I, V>> deferredLoader) {
      super(registryLoader, deferredLoader);
   }

   protected <I> SimpleDeferredRegistry(
      I input, DeferredRegistry.RegistryInitializer<V, SimpleRegistry<V>> registryInitializer, RegistryLoader<I, V> deferredLoader
   ) {
      super(input, registryInitializer, deferredLoader);
   }

   protected <I> SimpleDeferredRegistry(
      I input, DeferredRegistry.RegistryInitializer<V, SimpleRegistry<V>> registryInitializer, Supplier<RegistryLoader<I, V>> deferredLoader
   ) {
      super(input, registryInitializer, deferredLoader);
   }

   public static <I, V> SimpleDeferredRegistry<V> create(Function<RegistryLoader<I, V>, SimpleRegistry<V>> registryLoader, RegistryLoader<I, V> deferredLoader) {
      return new SimpleDeferredRegistry<>(registryLoader, deferredLoader);
   }

   public static <I, V> SimpleDeferredRegistry<V> create(
      Function<RegistryLoader<I, V>, SimpleRegistry<V>> registryLoader, Supplier<RegistryLoader<I, V>> deferredLoader
   ) {
      return new SimpleDeferredRegistry<>(registryLoader, deferredLoader);
   }

   public static <I, V> SimpleDeferredRegistry<V> create(
      I input, DeferredRegistry.RegistryInitializer<V, SimpleRegistry<V>> registryInitializer, RegistryLoader<I, V> deferredLoader
   ) {
      return new SimpleDeferredRegistry<>(input, registryInitializer, deferredLoader);
   }

   public static <I, V> SimpleDeferredRegistry<V> create(
      I input, DeferredRegistry.RegistryInitializer<V, SimpleRegistry<V>> registryInitializer, Supplier<RegistryLoader<I, V>> deferredLoader
   ) {
      return new SimpleDeferredRegistry<>(input, registryInitializer, deferredLoader);
   }

   public static <I, V> SimpleDeferredRegistry<V> create(I input, RegistryLoader<I, V> deferredLoader) {
      return create(input, SimpleRegistry::create, deferredLoader);
   }

   public static <I, V> SimpleDeferredRegistry<V> create(I input, Supplier<RegistryLoader<I, V>> deferredLoader) {
      return create(input, SimpleRegistry::create, deferredLoader);
   }
}
