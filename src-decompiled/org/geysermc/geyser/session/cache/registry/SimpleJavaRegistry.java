package org.geysermc.geyser.session.cache.registry;

import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jspecify.annotations.NonNull;

public class SimpleJavaRegistry<T> implements JavaRegistry<T> {
   protected final ObjectArrayList<RegistryEntryData<T>> entries = new ObjectArrayList<>();

   public void reset(List<RegistryEntryData<T>> entries) {
      this.entries.clear();
      this.entries.addAll(entries);
      this.entries.trim();
   }

   @NonNull
   @Override
   public Iterator<RegistryEntryData<T>> iterator() {
      return this.entries.iterator();
   }

   @Override
   public void forEach(Consumer<? super RegistryEntryData<T>> action) {
      this.entries.forEach(action);
   }

   @Override
   public Spliterator<RegistryEntryData<T>> spliterator() {
      return this.entries.spliterator();
   }

   @Override
   public List<RegistryEntryData<T>> entries() {
      return this.entries;
   }

   @Override
   public String toString() {
      return this.entries.toString();
   }
}
