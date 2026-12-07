package org.geysermc.geyser.registry;

import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class VersionedRegistry<V> extends AbstractMappedRegistry<Integer, V, Int2ObjectMap<V>> {
   protected <I> VersionedRegistry(I input, RegistryLoader<I, Int2ObjectMap<V>> registryLoader) {
      super(input, registryLoader);
   }

   @NonNull
   public V forVersion(int version) {
      Int2ObjectMap.Entry<V> current = null;

      for (Int2ObjectMap.Entry<V> entry : this.mappings.int2ObjectEntrySet()) {
         int currentVersion = entry.getIntKey();
         if (version >= currentVersion) {
            if (version == currentVersion) {
               return entry.getValue();
            }

            if (current == null || current.getIntKey() < currentVersion) {
               current = entry;
            }
         }
      }

      if (current == null) {
         throw new IllegalArgumentException("No appropriate value for version: " + version);
      } else {
         return current.getValue();
      }
   }

   public static <I, V> VersionedRegistry<V> create(RegistryLoader<I, Int2ObjectMap<V>> registryLoader) {
      return new VersionedRegistry<>(null, registryLoader);
   }

   public static <I, V> VersionedRegistry<V> create(I input, RegistryLoader<I, Int2ObjectMap<V>> registryLoader) {
      return new VersionedRegistry<>(input, registryLoader);
   }

   public static <I, V> VersionedRegistry<V> create(Supplier<RegistryLoader<I, Int2ObjectMap<V>>> registryLoader) {
      return new VersionedRegistry<>(null, registryLoader.get());
   }

   public static <I, V> VersionedRegistry<V> create(I input, Supplier<RegistryLoader<I, Int2ObjectMap<V>>> registryLoader) {
      return new VersionedRegistry<>(input, registryLoader.get());
   }
}
