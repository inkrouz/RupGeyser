package org.geysermc.geyser.registry;

import java.util.function.Consumer;
import org.geysermc.geyser.registry.loader.RegistryLoader;

public abstract class Registry<M> implements IRegistry<M> {
   protected M mappings;

   protected <I> Registry(I input, RegistryLoader<I, M> registryLoader) {
      this.mappings = registryLoader.load(input);
   }

   @Override
   public M get() {
      return this.mappings;
   }

   @Override
   public void set(M mappings) {
      this.mappings = mappings;
   }

   @Override
   public void register(Consumer<M> consumer) {
      consumer.accept(this.mappings);
   }
}
