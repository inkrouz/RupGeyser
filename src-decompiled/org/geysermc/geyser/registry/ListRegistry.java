package org.geysermc.geyser.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.registry.loader.RegistryLoader;
import org.jetbrains.annotations.NotNull;

public class ListRegistry<M> extends Registry<List<M>> implements Iterable<M> {
   private boolean frozen = false;

   protected <I> ListRegistry(I input, RegistryLoader<I, List<M>> registryLoader) {
      super(input, registryLoader);
   }

   @Nullable
   public M get(int index) {
      return index >= 0 && index < this.mappings.size() ? this.mappings.get(index) : null;
   }

   public M getOrDefault(int index, M defaultValue) {
      M value = this.get(index);
      return value == null ? defaultValue : value;
   }

   public M register(int index, M value) {
      if (this.frozen) {
         throw new IllegalStateException("Registry should not be modified after frozen!");
      } else {
         return this.mappings.set(index, value);
      }
   }

   public M registerWithAnyIndex(int index, M value, M defaultValue) {
      if (this.frozen) {
         throw new IllegalStateException("Registry should not be modified after frozen!");
      } else {
         if (this.mappings.size() <= index) {
            this.mappings.addAll(Collections.nCopies(index - this.mappings.size() + 1, defaultValue));
         }

         return this.mappings.set(index, value);
      }
   }

   @NotNull
   @Override
   public Iterator<M> iterator() {
      return this.get().iterator();
   }

   public void freeze() {
      if (!this.frozen) {
         this.frozen = true;
         if (this.mappings instanceof ArrayList<M> arrayList) {
            arrayList.trimToSize();
         }
      }
   }

   public static <I, M> ListRegistry<M> create(RegistryLoader<I, List<M>> registryLoader) {
      return new ListRegistry<>(null, registryLoader);
   }

   public static <I, M> ListRegistry<M> create(I input, RegistryLoader<I, List<M>> registryLoader) {
      return new ListRegistry<>(input, registryLoader);
   }

   public static <I, M> ListRegistry<M> create(I input, Supplier<RegistryLoader<I, List<M>>> registryLoader) {
      return new ListRegistry<>(input, registryLoader.get());
   }
}
