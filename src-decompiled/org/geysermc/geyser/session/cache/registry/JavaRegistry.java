package org.geysermc.geyser.session.cache.registry;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.jspecify.annotations.NonNull;

public interface JavaRegistry<T> extends Iterable<RegistryEntryData<T>> {
   @Nullable
   default T byId(@NonNegative int id) {
      return this.entryById(id).map(RegistryEntryData::data).orElse(null);
   }

   default Optional<RegistryEntryData<T>> entryById(@NonNegative int id) {
      List<RegistryEntryData<T>> entries = this.entries();
      return id >= 0 && id < entries.size() ? Optional.of(entries.get(id)) : Optional.empty();
   }

   @Nullable
   default T byKey(Key key) {
      return this.entryByKey(key).map(RegistryEntryData::data).orElse(null);
   }

   default Optional<RegistryEntryData<T>> entryByKey(Key key) {
      for (RegistryEntryData<T> entry : this.entries()) {
         if (entry.key().equals(key)) {
            return Optional.of(entry);
         }
      }

      return Optional.empty();
   }

   default int byValue(T value) {
      return this.entryByValue(value).map(RegistryEntryData::id).orElse(-1);
   }

   default Optional<RegistryEntryData<T>> entryByValue(T value) {
      for (RegistryEntryData<T> entry : this.entries()) {
         if (entry.data().equals(value)) {
            return Optional.of(entry);
         }
      }

      return Optional.empty();
   }

   default List<Key> keys() {
      return this.entries().stream().map(RegistryEntryData::key).toList();
   }

   default List<T> values() {
      return this.entries().stream().map(RegistryEntryData::data).toList();
   }

   default int size() {
      return this.entries().size();
   }

   @NonNull
   @Override
   default Iterator<RegistryEntryData<T>> iterator() {
      return this.entries().iterator();
   }

   List<RegistryEntryData<T>> entries();
}
