package org.geysermc.geyser.pack;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.pack.ResourcePackManifest;

public record GeyserResourcePackManifest(
   @SerializedName("format_version") int formatVersion,
   GeyserResourcePackManifest.Header header,
   Collection<GeyserResourcePackManifest.Module> modules,
   Collection<GeyserResourcePackManifest.Dependency> dependencies,
   Collection<GeyserResourcePackManifest.Subpack> subpacks,
   Collection<GeyserResourcePackManifest.Setting> settings
) implements ResourcePackManifest {
   public GeyserResourcePackManifest(
      int formatVersion,
      GeyserResourcePackManifest.Header header,
      Collection<GeyserResourcePackManifest.Module> modules,
      Collection<GeyserResourcePackManifest.Dependency> dependencies,
      Collection<GeyserResourcePackManifest.Subpack> subpacks,
      Collection<GeyserResourcePackManifest.Setting> settings
   ) {
      this.formatVersion = formatVersion;
      this.header = header;
      this.modules = ensureNonNull(modules);
      this.dependencies = ensureNonNull(dependencies);
      this.subpacks = ensureNonNull(subpacks);
      this.settings = ensureNonNull(settings);
   }

   static <T> Collection<T> ensureNonNull(Collection<T> collection) {
      return (Collection<T>)(collection == null ? Collections.emptyList() : Collections.unmodifiableCollection(collection));
   }

   public static record Dependency(UUID uuid, GeyserResourcePackManifest.Version version) implements ResourcePackManifest.Dependency {
   }

   public static record Header(
      UUID uuid,
      GeyserResourcePackManifest.Version version,
      String name,
      String description,
      @SerializedName("min_engine_version") GeyserResourcePackManifest.Version minimumSupportedMinecraftVersion
   ) implements ResourcePackManifest.Header {
   }

   public static record Module(UUID uuid, GeyserResourcePackManifest.Version version, String type, String description) implements ResourcePackManifest.Module {
   }

   public static record Setting(String type, String text) implements ResourcePackManifest.Setting {
   }

   public static record Subpack(@SerializedName("folder_name") String folderName, String name, @SerializedName("memory_tier") Float memoryTier)
      implements ResourcePackManifest.Subpack {
   }

   @JsonAdapter(GeyserResourcePackManifest.Version.VersionDeserializer.class)
   public static record Version(int major, int minor, int patch) implements ResourcePackManifest.Version {
      @NonNull
      @Override
      public String toString() {
         return this.major + "." + this.minor + "." + this.patch;
      }

      public static class VersionDeserializer implements JsonDeserializer<GeyserResourcePackManifest.Version> {
         public GeyserResourcePackManifest.Version deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            if (json.isJsonArray()) {
               JsonArray array = json.getAsJsonArray();
               return new GeyserResourcePackManifest.Version(array.get(0).getAsInt(), array.get(1).getAsInt(), array.get(2).getAsInt());
            } else if (json.isJsonPrimitive()) {
               String version = json.getAsJsonPrimitive().getAsString();
               String[] parts = version.split("\\.");
               int major = parts.length > 0 ? Integer.parseInt(parts[0]) : 0;
               int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
               int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
               return new GeyserResourcePackManifest.Version(major, minor, patch);
            } else {
               throw new JsonParseException("Unsure how to convert " + json + " to version");
            }
         }
      }
   }
}
