package org.geysermc.geyser.registry;

import java.util.function.Function;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class VersionedDeferredRegistry<V> extends AbstractMappedDeferredRegistry<Integer, V, Int2ObjectMap<V>, VersionedRegistry<V>> {
   protected <I> VersionedDeferredRegistry(
      Function<RegistryLoader<I, Int2ObjectMap<V>>, VersionedRegistry<V>> registryLoader, RegistryLoader<I, Int2ObjectMap<V>> deferredLoader
   ) {
      super(registryLoader, deferredLoader);
   }

   protected <I> VersionedDeferredRegistry(
      Function<RegistryLoader<I, Int2ObjectMap<V>>, VersionedRegistry<V>> registryLoader, Supplier<RegistryLoader<I, Int2ObjectMap<V>>> deferredLoader
   ) {
      super(registryLoader, deferredLoader);
   }

   protected <I> VersionedDeferredRegistry(
      I input,
      DeferredRegistry.RegistryInitializer<Int2ObjectMap<V>, VersionedRegistry<V>> registryInitializer,
      RegistryLoader<I, Int2ObjectMap<V>> deferredLoader
   ) {
      super(input, registryInitializer, deferredLoader);
   }

   protected <I> VersionedDeferredRegistry(
      I input,
      DeferredRegistry.RegistryInitializer<Int2ObjectMap<V>, VersionedRegistry<V>> registryInitializer,
      Supplier<RegistryLoader<I, Int2ObjectMap<V>>> deferredLoader
   ) {
      super(input, registryInitializer, deferredLoader);
   }

   @NonNull
   public V forVersion(int version) {
      return this.backingRegistry().forVersion(version);
   }

   public static <I, V> VersionedDeferredRegistry<V> create(
      Function<RegistryLoader<I, Int2ObjectMap<V>>, VersionedRegistry<V>> registryLoader, RegistryLoader<I, Int2ObjectMap<V>> deferredLoader
   ) {
      return new VersionedDeferredRegistry<>(registryLoader, deferredLoader);
   }

   public static <I, V> VersionedDeferredRegistry<V> create(
      Function<RegistryLoader<I, Int2ObjectMap<V>>, VersionedRegistry<V>> registryLoader, Supplier<RegistryLoader<I, Int2ObjectMap<V>>> deferredLoader
   ) {
      return new VersionedDeferredRegistry<>(registryLoader, deferredLoader);
   }

   public static <I, V> VersionedDeferredRegistry<V> create(
      I input,
      DeferredRegistry.RegistryInitializer<Int2ObjectMap<V>, VersionedRegistry<V>> registryInitializer,
      RegistryLoader<I, Int2ObjectMap<V>> deferredLoader
   ) {
      return new VersionedDeferredRegistry<>(input, registryInitializer, deferredLoader);
   }

   public static <I, V> VersionedDeferredRegistry<V> create(
      I input,
      DeferredRegistry.RegistryInitializer<Int2ObjectMap<V>, VersionedRegistry<V>> registryInitializer,
      Supplier<RegistryLoader<I, Int2ObjectMap<V>>> deferredLoader
   ) {
      return new VersionedDeferredRegistry<>(input, registryInitializer, deferredLoader);
   }
}
