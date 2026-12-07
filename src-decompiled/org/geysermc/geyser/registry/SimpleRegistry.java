package org.geysermc.geyser.registry;

import java.util.function.Supplier;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public class SimpleRegistry<M> extends Registry<M> {
   private <I> SimpleRegistry(I input, RegistryLoader<I, M> registryLoader) {
      super(input, registryLoader);
   }

   public static <I, M> SimpleRegistry<M> create(Supplier<RegistryLoader<I, M>> registryLoader) {
      return new SimpleRegistry<>(null, registryLoader.get());
   }

   public static <I, M> SimpleRegistry<M> create(I input, Supplier<RegistryLoader<I, M>> registryLoader) {
      return new SimpleRegistry<>(input, registryLoader.get());
   }

   public static <I, M> SimpleRegistry<M> create(RegistryLoader<I, M> registryLoader) {
      return new SimpleRegistry<>(null, registryLoader);
   }

   public static <I, M> SimpleRegistry<M> create(I input, RegistryLoader<I, M> registryLoader) {
      return new SimpleRegistry<>(input, registryLoader);
   }
}
