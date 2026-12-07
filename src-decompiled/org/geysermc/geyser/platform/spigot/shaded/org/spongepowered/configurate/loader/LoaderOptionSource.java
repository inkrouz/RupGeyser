package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader;

import java.util.Arrays;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.Scalars;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.SerializationException;

public interface LoaderOptionSource {
   static LoaderOptionSource environmentVariables() {
      return LoaderOptionSources.ENVIRONMENT;
   }

   static LoaderOptionSource environmentVariables(final String prefix) {
      return new LoaderOptionSources.EnvironmentVariables(Objects.requireNonNull(prefix, "prefix"));
   }

   static LoaderOptionSource systemProperties() {
      return LoaderOptionSources.SYSTEM_PROPERTIES;
   }

   static LoaderOptionSource systemProperties(final String prefix) {
      return new LoaderOptionSources.SystemProperties(Objects.requireNonNull(prefix, "prefix"));
   }

   static LoaderOptionSource node(final ConfigurationNode node) {
      return new LoaderOptionSources.Node(Objects.requireNonNull(node, "node"));
   }

   static LoaderOptionSource composite(final LoaderOptionSource... sources) {
      return new LoaderOptionSources.Composite(Arrays.copyOf(sources, sources.length));
   }

   @Nullable
   String get(String... path);

   default String getOr(final String defaultValue, final String... path) {
      String value = this.get(path);
      return value == null ? defaultValue : value;
   }

   default <T extends Enum<T>> T getEnum(final Class<T> enumClazz, final String... path) {
      String value = this.get(path);

      try {
         return (T)(value == null ? null : Scalars.ENUM.deserialize(enumClazz, value));
      } catch (SerializationException var5) {
         return null;
      }
   }

   default <T extends Enum<T>> T getEnum(final Class<T> enumClazz, final T defaultValue, final String... path) {
      T value = this.getEnum(enumClazz, path);
      return value == null ? defaultValue : value;
   }

   default int getInt(final int defaultValue, final String... path) {
      String value = this.get(path);
      if (value == null) {
         return defaultValue;
      } else {
         Integer attempt = Scalars.INTEGER.tryDeserialize(value);
         return attempt == null ? defaultValue : attempt;
      }
   }

   default double getDouble(final double defaultValue, final String... path) {
      String value = this.get(path);
      if (value == null) {
         return defaultValue;
      } else {
         Double attempt = Scalars.DOUBLE.tryDeserialize(value);
         return attempt == null ? defaultValue : attempt;
      }
   }

   default boolean getBoolean(final boolean defaultValue, final String... path) {
      String value = this.get(path);
      if (value == null) {
         return defaultValue;
      } else {
         Boolean attempt = Scalars.BOOLEAN.tryDeserialize(value);
         return attempt == null ? defaultValue : attempt;
      }
   }
}
