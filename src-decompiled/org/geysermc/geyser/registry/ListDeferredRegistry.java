package org.geysermc.geyser.registry;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class ListDeferredRegistry<V> extends DeferredRegistry<List<V>, ListRegistry<V>> {
   protected <I> ListDeferredRegistry(Function<RegistryLoader<I, List<V>>, ListRegistry<V>> registryLoader, RegistryLoader<I, List<V>> deferredLoader) {
      super(registryLoader, deferredLoader);
   }

   protected <I> ListDeferredRegistry(Function<RegistryLoader<I, List<V>>, ListRegistry<V>> registryLoader, Supplier<RegistryLoader<I, List<V>>> deferredLoader) {
      super(registryLoader, deferredLoader);
   }

   protected <I> ListDeferredRegistry(
      I input, DeferredRegistry.RegistryInitializer<List<V>, ListRegistry<V>> registryInitializer, RegistryLoader<I, List<V>> deferredLoader
   ) {
      super(input, registryInitializer, deferredLoader);
   }

   protected <I> ListDeferredRegistry(
      I input, DeferredRegistry.RegistryInitializer<List<V>, ListRegistry<V>> registryInitializer, Supplier<RegistryLoader<I, List<V>>> deferredLoader
   ) {
      super(input, registryInitializer, deferredLoader);
   }

   @Nullable
   public V get(int index) {
      return this.backingRegistry().get(index);
   }

   public V getOrDefault(int index, V defaultValue) {
      return this.backingRegistry().getOrDefault(index, defaultValue);
   }

   public V register(int index, V value) {
      return this.backingRegistry().register(index, value);
   }

   public V registerWithAnyIndex(int index, V value, V defaultValue) {
      return this.backingRegistry().registerWithAnyIndex(index, value, defaultValue);
   }

   public void freeze() {
      this.backingRegistry().freeze();
   }

   public static <I, V> ListDeferredRegistry<V> create(
      Function<RegistryLoader<I, List<V>>, ListRegistry<V>> registryLoader, RegistryLoader<I, List<V>> deferredLoader
   ) {
      return new ListDeferredRegistry<>(registryLoader, deferredLoader);
   }

   public static <I, V> ListDeferredRegistry<V> create(
      Function<RegistryLoader<I, List<V>>, ListRegistry<V>> registryLoader, Supplier<RegistryLoader<I, List<V>>> deferredLoader
   ) {
      return new ListDeferredRegistry<>(registryLoader, deferredLoader);
   }

   public static <I, V> ListDeferredRegistry<V> create(
      I input, DeferredRegistry.RegistryInitializer<List<V>, ListRegistry<V>> registryInitializer, RegistryLoader<I, List<V>> deferredLoader
   ) {
      return new ListDeferredRegistry<>(input, registryInitializer, deferredLoader);
   }

   public static <I, V> ListDeferredRegistry<V> create(
      I input, DeferredRegistry.RegistryInitializer<List<V>, ListRegistry<V>> registryInitializer, Supplier<RegistryLoader<I, List<V>>> deferredLoader
   ) {
      return new ListDeferredRegistry<>(input, registryInitializer, deferredLoader);
   }

   public static <I, V> ListDeferredRegistry<V> create(I input, RegistryLoader<I, List<V>> deferredLoader) {
      return create(input, ListRegistry::create, deferredLoader);
   }

   public static <I, V> ListDeferredRegistry<V> create(I input, Supplier<RegistryLoader<I, List<V>>> deferredLoader) {
      return create(input, ListRegistry::create, deferredLoader);
   }
}
