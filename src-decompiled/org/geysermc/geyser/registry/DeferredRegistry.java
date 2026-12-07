package org.geysermc.geyser.registry;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import org.geysermc.geyser.registry.loader.RegistryLoader;
import org.geysermc.geyser.registry.loader.RegistryLoaders;

class DeferredRegistry<M, R extends IRegistry<M>> implements IRegistry<M> {
   private final R backingRegistry;
   private final Supplier<M> loader;
   private boolean loaded;

   protected <I> DeferredRegistry(Function<RegistryLoader<I, M>, R> registryLoader, RegistryLoader<I, M> deferredLoader) {
      this.backingRegistry = registryLoader.apply(RegistryLoaders.uninitialized());
      this.loader = () -> deferredLoader.load(null);
   }

   protected <I> DeferredRegistry(Function<RegistryLoader<I, M>, R> registryLoader, Supplier<RegistryLoader<I, M>> deferredLoader) {
      this.backingRegistry = registryLoader.apply(RegistryLoaders.uninitialized());
      this.loader = () -> deferredLoader.get().load(null);
   }

   protected <I> DeferredRegistry(I input, DeferredRegistry.RegistryInitializer<M, R> registryInitializer, RegistryLoader<I, M> deferredLoader) {
      this.backingRegistry = registryInitializer.initialize(input, RegistryLoaders.uninitialized());
      this.loader = () -> deferredLoader.load(input);
   }

   protected <I> DeferredRegistry(I input, DeferredRegistry.RegistryInitializer<M, R> registryInitializer, Supplier<RegistryLoader<I, M>> deferredLoader) {
      this.backingRegistry = registryInitializer.initialize(input, RegistryLoaders.uninitialized());
      this.loader = () -> deferredLoader.get().load(input);
   }

   protected R backingRegistry() {
      return this.backingRegistry;
   }

   @Override
   public M get() {
      if (!this.loaded) {
         throw new IllegalStateException("Registry has not been loaded yet!");
      } else {
         return this.backingRegistry.get();
      }
   }

   @Override
   public void set(M mappings) {
      this.backingRegistry.set(mappings);
   }

   @Override
   public void register(Consumer<M> consumer) {
      if (!this.loaded) {
         throw new IllegalStateException("Registry has not been loaded yet!");
      } else {
         this.backingRegistry.register(consumer);
      }
   }

   public void load() {
      this.backingRegistry.set(this.loader.get());
      this.loaded = true;
   }

   public boolean loaded() {
      return this.loaded;
   }

   public interface RegistryInitializer<M, R extends IRegistry<M>> {
      <I> R initialize(I input, RegistryLoader<I, M> registryLoader);
   }
}
