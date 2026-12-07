package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader;

import java.util.Locale;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;

final class LoaderOptionSources {
   static final LoaderOptionSource ENVIRONMENT = new LoaderOptionSources.EnvironmentVariables("CONFIGURATE");
   static final LoaderOptionSource SYSTEM_PROPERTIES = new LoaderOptionSources.SystemProperties("configurate");

   private LoaderOptionSources() {
   }

   static final class Composite implements LoaderOptionSource {
      private final LoaderOptionSource[] sources;

      Composite(final LoaderOptionSource[] sources) {
         this.sources = sources;
      }

      @Nullable
      @Override
      public String get(final String... path) {
         if (path.length == 0) {
            throw new IllegalArgumentException("A provided path must have at least one element");
         } else {
            for (LoaderOptionSource source : this.sources) {
               String result = source.get(path);
               if (result != null) {
                  return result;
               }
            }

            return null;
         }
      }
   }

   static final class EnvironmentVariables implements LoaderOptionSource {
      private static final char ENVIORNMENT_VAR_SEPARATOR = '_';
      private final String prefix;

      EnvironmentVariables(final String prefix) {
         this.prefix = prefix.toUpperCase(Locale.ROOT);
      }

      @Nullable
      @Override
      public String get(final String... path) {
         if (path.length == 0) {
            throw new IllegalArgumentException("A provided path must have at least one element");
         } else {
            StringBuilder varName = new StringBuilder(this.prefix);

            for (String element : path) {
               varName.append('_').append(element.toUpperCase(Locale.ROOT));
            }

            return System.getenv(varName.toString());
         }
      }
   }

   static final class Node implements LoaderOptionSource {
      private final ConfigurationNode source;

      Node(final ConfigurationNode source) {
         this.source = source;
      }

      @Nullable
      @Override
      public String get(final String... path) {
         if (path.length == 0) {
            throw new IllegalArgumentException("A provided path must have at least one element");
         } else {
            return this.source.node(path).getString();
         }
      }
   }

   static final class SystemProperties implements LoaderOptionSource {
      private static final char SYSTEM_PROPERTY_SEPARATOR = '.';
      private final String prefix;

      SystemProperties(final String prefix) {
         this.prefix = prefix;
      }

      @Nullable
      @Override
      public String get(final String... path) {
         if (path.length == 0) {
            throw new IllegalArgumentException("A provided path must have at least one element");
         } else {
            StringBuilder varName = new StringBuilder(this.prefix);

            for (String element : path) {
               varName.append('.').append(element);
            }

            return System.getProperty(varName.toString());
         }
      }
   }
}
