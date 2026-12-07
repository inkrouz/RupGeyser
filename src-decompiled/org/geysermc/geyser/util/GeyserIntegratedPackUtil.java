package org.geysermc.geyser.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.pack.PackCodec;
import org.geysermc.geyser.api.pack.PathPackCodec;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.pack.ResourcePackManifest;
import org.geysermc.geyser.api.pack.UrlPackCodec;
import org.geysermc.geyser.api.pack.exception.ResourcePackException;
import org.geysermc.geyser.api.pack.option.PriorityOption;
import org.geysermc.geyser.event.type.GeyserDefineResourcePacksEventImpl;
import org.geysermc.geyser.pack.GeyserResourcePack;
import org.geysermc.geyser.pack.ResourcePackHolder;
import org.geysermc.geyser.registry.loader.ResourcePackLoader;

public interface GeyserIntegratedPackUtil {
   Path CACHE = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("cache");
   Path PACK_PATH = CACHE.resolve("GeyserIntegratedPack.mcpack");
   UUID OPTIONAL_PACK_UUID = UUID.fromString("e5f5c938-a701-11eb-b2a3-047d7bb283ba");
   UUID INTEGRATED_PACK_UUID = UUID.fromString("2254393d-8430-45b0-838a-bd397828c765");
   AtomicReference<ResourcePackManifest.Version> INTEGRATED_PACK_VERSION = new AtomicReference<>();
   AtomicBoolean PACK_ENABLED = new AtomicBoolean(GeyserImpl.getInstance().config().gameplay().enableIntegratedPack());

   default void registerGeyserPack(GeyserDefineResourcePacksEventImpl event) {
      if (GeyserImpl.getInstance().config().gameplay().enableIntegratedPack()) {
         try {
            Files.createDirectories(CACHE);
            Files.copy(
               GeyserImpl.getInstance().getBootstrap().getResourceOrThrow("GeyserIntegratedPack.mcpack"), PACK_PATH, StandardCopyOption.REPLACE_EXISTING
            );
         } catch (Exception var5) {
            GeyserImpl.getInstance().getLogger().error("Could not copy over Geyser integrated resource pack!", var5);
            PACK_ENABLED.set(false);
            return;
         }

         GeyserResourcePack integrated = ResourcePackLoader.readPack(PACK_PATH).build();
         INTEGRATED_PACK_VERSION.set(integrated.manifest().header().version());

         try {
            event.getPacks().put(INTEGRATED_PACK_UUID, ResourcePackHolder.of(integrated));
            event.registerOptions(INTEGRATED_PACK_UUID, PriorityOption.LOW);
            PACK_ENABLED.set(true);
         } catch (Exception var4) {
            GeyserImpl.getInstance().getLogger().error("Could not register GeyserIntegratedPack!", var4);
            PACK_ENABLED.set(false);
         }
      }
   }

   default void preProcessPack(GeyserResourcePack pack) {
      if (PACK_ENABLED.get()) {
         if (Objects.equals(pack.uuid(), INTEGRATED_PACK_UUID)) {
            this.handleDuplicateIntegratedPack(pack);
         } else {
            if (Objects.equals(pack.uuid(), OPTIONAL_PACK_UUID)) {
               this.handleOptionalPack(pack);
            }
         }
      }
   }

   default void handleDuplicateIntegratedPack(ResourcePack duplicate) {
      ResourcePackManifest.Version version = duplicate.manifest().header().version();
      if (duplicate.codec() instanceof UrlPackCodec) {
         if (Objects.equals(version, INTEGRATED_PACK_VERSION.get())) {
            GeyserImpl.getInstance().getLogger().debug("Found GeyserIntegratedPack sent via UrlPackCodec (version: %s)!".formatted(version));
         } else {
            GeyserImpl.getInstance()
               .getLogger()
               .warning(
                  "Found GeyserIntegratedPack sent via UrlPackCodec, but the version differs! "
                     + "(found: %s, expected: %s). Skipping our own, but things may not work as expected!".formatted(duplicate, INTEGRATED_PACK_VERSION.get())
               );
         }

         this.unregisterIntegratedPack();
         PACK_ENABLED.set(true);
      } else {
         throw new ResourcePackException(ResourcePackException.Cause.DUPLICATE);
      }
   }

   default void handleOptionalPack(ResourcePack pack) {
      if (pack.codec() instanceof UrlPackCodec) {
         GeyserImpl.getInstance()
            .getLogger()
            .warning(
               "Detected GeyserOptionalPack sent via the UrlPackCodec! Please migrate to sending the GeyserIntegratedPack instead - it will be required in the future for advanced features to work correctly!"
            );
      } else {
         GeyserImpl.getInstance()
            .getLogger()
            .warning(
               "Detected GeyserOptionalPack! It should be removed "
                  + this.warnMessageLocation(pack.codec())
                  + ", as Geyser now includes an improved version of this resource pack by default!"
            );
      }

      GeyserImpl.getInstance().getLogger().warning("Disabling the integrated pack...");
      this.unregisterIntegratedPack();
      PACK_ENABLED.set(false);
   }

   default String warnMessageLocation(PackCodec codec) {
      if (codec instanceof PathPackCodec pathPackCodec) {
         try {
            return "(found in: %s)".formatted(GeyserImpl.getInstance().getBootstrap().getConfigFolder().relativize(pathPackCodec.path()));
         } catch (Exception var4) {
            return "(found in: %s)".formatted(pathPackCodec.path());
         }
      } else {
         return "(registered with codec: %s)".formatted(codec);
      }
   }

   void unregisterIntegratedPack();

   boolean integratedPackRegistered();

   default boolean isIntegratedPackActive() {
      return GeyserImpl.getInstance().config().gameplay().enableIntegratedPack() && this.integratedPackRegistered();
   }
}
