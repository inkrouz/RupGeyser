package org.geysermc.geyser.registry.loader;

import java.util.List;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.type.UtilMappings;

public final class RegistryLoaders {
   public static final NbtRegistryLoader NBT = new NbtRegistryLoader();
   public static final BiomeLoader BIOME_LOADER = new BiomeLoader();
   public static final ResourcePackLoader RESOURCE_PACKS = new ResourcePackLoader();
   public static final UtilMappings.Loader<List<Key>> UTIL_MAPPINGS_KEYS = new UtilMappings.Loader<>();

   public static <V> RegistryLoader<Object, V> empty(@NonNull Supplier<V> supplier) {
      return input -> supplier.get();
   }

   public static <I, V> RegistryLoader<I, V> uninitialized() {
      return input -> null;
   }

   private RegistryLoaders() {
   }
}
