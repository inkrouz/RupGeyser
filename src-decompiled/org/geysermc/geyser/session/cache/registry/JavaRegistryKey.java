package org.geysermc.geyser.session.cache.registry;

import java.util.Optional;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;

public record JavaRegistryKey<T>(Key registryKey, JavaRegistryKey.RegistryLookup<T> lookup) {
   public int networkId(GeyserSession session, T object) {
      return this.networkId(session.getRegistryCache(), object);
   }

   public int networkId(JavaRegistryProvider registries, T object) {
      return this.entry(registries, object).map(RegistryEntryData::id).orElse(-1);
   }

   public int networkId(GeyserSession session, Key key) {
      return this.networkId(session.getRegistryCache(), key);
   }

   public int networkId(JavaRegistryProvider registries, Key key) {
      return this.entry(registries, key).map(RegistryEntryData::id).orElse(-1);
   }

   @Nullable
   public Key key(GeyserSession session, T object) {
      return this.key(session.getRegistryCache(), object);
   }

   @Nullable
   public Key key(JavaRegistryProvider registries, T object) {
      return this.entry(registries, object).map(RegistryEntryData::key).orElse(null);
   }

   @Nullable
   public Key key(GeyserSession session, int networkId) {
      return this.key(session.getRegistryCache(), networkId);
   }

   @Nullable
   public Key key(JavaRegistryProvider registries, int networkId) {
      return this.entry(registries, networkId).map(RegistryEntryData::key).orElse(null);
   }

   @Nullable
   public T value(GeyserSession session, int networkId) {
      return this.value(session.getRegistryCache(), networkId);
   }

   @Nullable
   public T value(JavaRegistryProvider registries, int networkId) {
      return this.entry(registries, networkId).map(RegistryEntryData::data).orElse(null);
   }

   @Nullable
   public T value(GeyserSession session, Key key) {
      return this.value(session.getRegistryCache(), key);
   }

   @Nullable
   public T value(JavaRegistryProvider registries, Key key) {
      return this.entry(registries, key).map(RegistryEntryData::data).orElse(null);
   }

   private Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, T object) {
      return this.lookup.entry(registries, this, object);
   }

   private Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, int networkId) {
      return this.lookup.entry(registries, this, networkId);
   }

   private Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, Key key) {
      return this.lookup.entry(registries, this, key);
   }

   @NonNull
   @Override
   public String toString() {
      return "Java registry: " + this.registryKey;
   }

   public interface RegistryLookup<T> {
      Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registry, int networkId);

      Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registry, Key key);

      Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registry, T object);
   }
}
