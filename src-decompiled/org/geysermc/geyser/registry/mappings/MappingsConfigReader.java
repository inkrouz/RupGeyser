package org.geysermc.geyser.registry.mappings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.jetbrains.annotations.VisibleForTesting;

public final class MappingsConfigReader {
   private MappingsConfigReader() {
   }

   public static <K, V> void loadCustomMappingsFromJson(MappingsType<K, V> type, BiConsumer<K, V> consumer) {
      getCustomMappingsDirectoryAndEnsureItExists().ifPresent(customMappingsDirectory -> {
         Path[] mappingsFiles = getCustomMappingsFiles(customMappingsDirectory);

         for (Path mappingsFile : mappingsFiles) {
            readCustomMappings(type, mappingsFile, consumer);
         }
      });
   }

   public static Optional<Path> getCustomMappingsDirectoryAndEnsureItExists() {
      Path customMappingsDirectory = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("custom_mappings");
      return !ensureMappingsDirectory(customMappingsDirectory) ? Optional.empty() : Optional.of(customMappingsDirectory);
   }

   private static boolean ensureMappingsDirectory(Path mappingsDirectory) {
      if (!Files.exists(mappingsDirectory)) {
         try {
            Files.createDirectories(mappingsDirectory);
            return true;
         } catch (IOException var2) {
            GeyserImpl.getInstance().getLogger().error("Failed to create mappings directory", var2);
            return false;
         }
      } else {
         return true;
      }
   }

   private static Path[] getCustomMappingsFiles(Path directory) {
      try {
         Path[] var2;
         try (Stream<Path> paths = Files.walk(directory)) {
            var2 = paths.filter(child -> child.toString().endsWith(".json")).toArray(Path[]::new);
         }

         return var2;
      } catch (IOException var6) {
         GeyserImpl.getInstance().getLogger().error("Failed to gather custom mappings files in directory " + directory, var6);
         return new Path[0];
      }
   }

   @VisibleForTesting
   public static <K, V> void readCustomMappings(MappingsType<K, V> type, Path file, BiConsumer<K, V> consumer) {
      JsonObject mappingsRoot = getMappingsRoot(file);
      if (mappingsRoot != null) {
         JsonElement mappings = mappingsRoot.get(type.name());
         if (mappings != null) {
            if (!mappings.isJsonObject()) {
               GeyserImpl.getInstance().getLogger().error("Mappings file " + file + " has an invalid " + type.name() + " mappings definition");
            } else {
               int formatVersion = mappingsRoot.get("format_version").getAsInt();
               MappingsReader<K, V> reader = type.readers().getOrDefault(formatVersion, null);
               if (reader == null) {
                  GeyserImpl.getInstance()
                     .getLogger()
                     .error("Mappings file " + file + " has an unsupported format version (" + formatVersion + ") for " + type.name() + " mappings");
               } else {
                  reader.read(file, mappings.getAsJsonObject(), consumer);
               }
            }
         }
      }
   }

   @Nullable
   private static JsonObject getMappingsRoot(Path file) {
      JsonObject mappingsRoot;
      try (FileReader reader = new FileReader(file.toFile())) {
         mappingsRoot = (JsonObject)new JsonParser().parse(reader);
      } catch (IOException var7) {
         GeyserImpl.getInstance().getLogger().error("Failed to read custom mapping file: " + file, var7);
         return null;
      }

      if (!mappingsRoot.has("format_version")) {
         GeyserImpl.getInstance().getLogger().error("Mappings file " + file + " is missing the format version field!");
         return null;
      } else {
         return mappingsRoot;
      }
   }
}
