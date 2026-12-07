package org.geysermc.geyser.registry;

import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class ArrayRegistry<M> extends Registry<M[]> {
   protected <I> ArrayRegistry(I input, RegistryLoader<I, M[]> registryLoader) {
      super(input, registryLoader);
   }

   @Nullable
   public M get(int index) {
      return index >= ((Object[])this.mappings).length ? null : this.mappings[index];
   }

   public M getOrDefault(int index, M defaultValue) {
      M value = this.get(index);
      return value == null ? defaultValue : value;
   }

   public M register(int index, M value) {
      return this.mappings[index] = value;
   }

   public static <I, M> ArrayRegistry<M> create(Supplier<RegistryLoader<I, M[]>> registryLoader) {
      return new ArrayRegistry<>(null, registryLoader.get());
   }

   public static <I, M> ArrayRegistry<M> create(I input, Supplier<RegistryLoader<I, M[]>> registryLoader) {
      return new ArrayRegistry<>(input, registryLoader.get());
   }

   public static <I, M> ArrayRegistry<M> create(RegistryLoader<I, M[]> registryLoader) {
      return new ArrayRegistry<>(null, registryLoader);
   }

   public static <I, M> ArrayRegistry<M> create(I input, RegistryLoader<I, M[]> registryLoader) {
      return new ArrayRegistry<>(input, registryLoader);
   }
}
