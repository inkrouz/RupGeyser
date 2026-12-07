package org.geysermc.geyser.api.pack;

import java.util.Collection;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public interface ResourcePackManifest {
   int formatVersion();

   ResourcePackManifest.Header header();

   Collection<? extends ResourcePackManifest.Module> modules();

   Collection<? extends ResourcePackManifest.Dependency> dependencies();

   Collection<? extends ResourcePackManifest.Subpack> subpacks();

   Collection<? extends ResourcePackManifest.Setting> settings();

   public interface Dependency {
      UUID uuid();

      ResourcePackManifest.Version version();
   }

   public interface Header {
      UUID uuid();

      ResourcePackManifest.Version version();

      String name();

      String description();

      ResourcePackManifest.Version minimumSupportedMinecraftVersion();
   }

   public interface Module {
      UUID uuid();

      ResourcePackManifest.Version version();

      String type();

      String description();
   }

   public interface Setting {
      String type();

      String text();
   }

   public interface Subpack {
      String folderName();

      String name();

      @Nullable
      Float memoryTier();
   }

   public interface Version {
      int major();

      int minor();

      int patch();

      @Override
      String toString();
   }
}
