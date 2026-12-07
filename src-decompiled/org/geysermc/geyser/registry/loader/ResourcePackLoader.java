package org.geysermc.geyser.registry.loader;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.lifecycle.GeyserLoadResourcePacksEvent;
import org.geysermc.geyser.api.pack.PathPackCodec;
import org.geysermc.geyser.api.pack.ResourcePackManifest;
import org.geysermc.geyser.api.pack.UrlPackCodec;
import org.geysermc.geyser.event.type.GeyserDefineResourcePacksEventImpl;
import org.geysermc.geyser.pack.GeyserResourcePack;
import org.geysermc.geyser.pack.GeyserResourcePackManifest;
import org.geysermc.geyser.pack.ResourcePackHolder;
import org.geysermc.geyser.pack.SkullResourcePackManager;
import org.geysermc.geyser.pack.path.GeyserPathPackCodec;
import org.geysermc.geyser.pack.url.GeyserUrlPackCodec;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.util.FileUtils;
import org.geysermc.geyser.util.WebUtils;

public class ResourcePackLoader implements RegistryLoader<Path, Map<UUID, ResourcePackHolder>> {
   private static final Cache<String, UrlPackCodec> CACHED_FAILED_PACKS = CacheBuilder.newBuilder().expireAfterWrite(15L, TimeUnit.MINUTES).build();
   static final PathMatcher PACK_MATCHER = FileSystems.getDefault().getPathMatcher("glob:**.{zip,mcpack}");
   private static final boolean SHOW_RESOURCE_PACK_LENGTH_WARNING = Boolean.parseBoolean(System.getProperty("Geyser.ShowResourcePackLengthWarning", "true"));

   public Map<UUID, ResourcePackHolder> load(Path directory) {
      Map<UUID, ResourcePackHolder> packMap = new Object2ObjectOpenHashMap<>();
      if (!Files.exists(directory)) {
         try {
            Files.createDirectory(directory);
         } catch (IOException var12) {
            GeyserImpl.getInstance().getLogger().error("Could not create packs directory", var12);
         }
      }

      List<Path> resourcePacks;
      try (Stream<Path> stream = Files.list(directory)) {
         resourcePacks = stream.filter(PACK_MATCHER::matches).collect(Collectors.toCollection(ArrayList::new));
      } catch (Exception var14) {
         GeyserImpl.getInstance().getLogger().error("Could not list packs directory", var14);
         resourcePacks = new ArrayList<>();
      }

      Path skullResourcePack = SkullResourcePackManager.createResourcePack();
      if (skullResourcePack != null) {
         resourcePacks.add(skullResourcePack);
      }

      GeyserLoadResourcePacksEvent event = new GeyserLoadResourcePacksEvent(resourcePacks);
      GeyserImpl.getInstance().eventBus().fire(event);
      GeyserDefineResourcePacksEventImpl defineEvent = new GeyserDefineResourcePacksEventImpl(packMap);

      for (Path path : event.resourcePacks()) {
         try {
            defineEvent.register(readPack(path).build());
         } catch (Exception var10) {
            GeyserImpl.getInstance().getLogger().error(GeyserLocale.getLocaleStringLog("geyser.resource_pack.broken", path));
            var10.printStackTrace();
         }
      }

      this.loadRemotePacks(defineEvent);
      GeyserImpl.getInstance().eventBus().fire(defineEvent);
      cleanupRemotePacks();
      return defineEvent.getPacks();
   }

   public static GeyserResourcePack.Builder readPack(Path path) throws IllegalArgumentException {
      if (!PACK_MATCHER.matches(path)) {
         throw new IllegalArgumentException("Resource pack " + path.getFileName() + " must be a .zip or .mcpack file!");
      } else {
         ResourcePackManifest manifest = readManifest(path, path.getFileName().toString());

         String contentKey;
         try {
            Path keyFile = path.resolveSibling(path.getFileName().toString() + ".key");
            contentKey = Files.exists(keyFile) ? Files.readString(keyFile, StandardCharsets.UTF_8) : "";
         } catch (IOException var4) {
            GeyserImpl.getInstance().getLogger().error("Failed to read content key for resource pack " + path.getFileName(), var4);
            contentKey = "";
         }

         return new GeyserResourcePack.Builder(new GeyserPathPackCodec(path), manifest, contentKey);
      }
   }

   public static GeyserResourcePack.Builder readPack(GeyserUrlPackCodec codec) throws IllegalArgumentException {
      Path path = codec.getFallback().path();
      ResourcePackManifest manifest = readManifest(path, codec.url());
      return new GeyserResourcePack.Builder(codec, manifest);
   }

   private static ResourcePackManifest readManifest(Path path, String packLocation) throws IllegalArgumentException {
      AtomicReference<GeyserResourcePackManifest> manifestReference = new AtomicReference<>();

      try {
         GeyserResourcePackManifest var6;
         try (
            ZipFile zip = new ZipFile(path.toFile());
            Stream<? extends ZipEntry> stream = zip.stream();
         ) {
            stream.forEach(
               x -> {
                  String name = x.getName();
                  if (SHOW_RESOURCE_PACK_LENGTH_WARNING && name.length() >= 80) {
                     GeyserImpl.getInstance()
                        .getLogger()
                        .warning(
                           "The resource pack "
                              + packLocation
                              + " has a file in it that meets or exceeds 80 characters in its path ("
                              + name
                              + ", "
                              + name.length()
                              + " characters long). This will cause problems on some Bedrock platforms. Please rename it to be shorter, or reduce the amount of folders needed to get to the file."
                        );
                  }

                  if (name.contains("manifest.json")) {
                     try {
                        GeyserResourcePackManifest manifestx = FileUtils.loadJson(zip.getInputStream(x), GeyserResourcePackManifest.class);
                        if (manifestx.header().uuid() != null) {
                           manifestReference.set(manifestx);
                        }
                     } catch (IOException var6x) {
                        var6x.printStackTrace();
                     }
                  }
               }
            );
            GeyserResourcePackManifest manifest = manifestReference.get();
            if (manifest == null) {
               throw new IllegalArgumentException(packLocation + " does not contain a valid pack_manifest.json or manifest.json");
            }

            var6 = manifest;
         }

         return var6;
      } catch (Exception var11) {
         throw new IllegalArgumentException(GeyserLocale.getLocaleStringLog("geyser.resource_pack.broken", packLocation), var11);
      }
   }

   private void loadRemotePacks(GeyserDefineResourcePacksEventImpl event) {
      GeyserImpl instance = GeyserImpl.getInstance();
      Path cachedDirectory = instance.getBootstrap().getConfigFolder().resolve("cache").resolve("remote_packs");
      if (!Files.exists(cachedDirectory)) {
         try {
            Files.createDirectories(cachedDirectory);
         } catch (IOException var8) {
            instance.getLogger().error("Could not create remote pack cache directory", var8);
            return;
         }
      }

      for (String url : instance.config().advanced().resourcePackUrls()) {
         try {
            event.register(new GeyserUrlPackCodec(url).create());
         } catch (Throwable var9) {
            instance.getLogger().error(GeyserLocale.getLocaleStringLog("geyser.resource_pack.broken", url));
            instance.getLogger().error(var9.getMessage());
            if (instance.getLogger().isDebug()) {
               var9.printStackTrace();
            }
         }
      }
   }

   public static void testRemotePack(GeyserSession session, GeyserUrlPackCodec codec, ResourcePackHolder holder) {
      if (CACHED_FAILED_PACKS.getIfPresent(codec.url()) == null) {
         CACHED_FAILED_PACKS.put(codec.url(), codec);
         GeyserImpl.getInstance()
            .getLogger()
            .warning(
               "Bedrock client (%s, playing on %s) was not able to download the resource pack at %s!"
                  .formatted(session.bedrockUsername(), session.getClientData().getDeviceOs().name(), codec.url())
            );
         if (!((Map)Registries.RESOURCE_PACKS.get()).containsKey(holder.uuid())) {
            GeyserImpl.getInstance().getLogger().warning("Skipping remote resource pack check as pack is not present in global resource pack registry.");
            return;
         }

         codec.testForChanges(holder);
      }
   }

   public static CompletableFuture<PathPackCodec> downloadPack(String url, boolean force) throws IllegalArgumentException {
      return CompletableFuture.supplyAsync(
         () -> {
            Path path;
            try {
               path = WebUtils.downloadRemotePack(url, force);
            } catch (Throwable var7) {
               throw new CompletionException(var7);
            }

            if (!PACK_MATCHER.matches(path)) {
               throw new IllegalArgumentException("Invalid pack format from url %s! Not a .zip or .mcpack file.".formatted(url));
            } else {
               try (ZipFile zip = new ZipFile(path.toFile())) {
                  if (zip.stream().noneMatch(x -> x.getName().contains("manifest.json"))) {
                     throw new IllegalArgumentException("The pack at the url " + url + " does not contain a manifest file!");
                  }

                  if ((zip.getEntry("manifest.json") != null || zip.getEntry("pack_manifest.json") != null) && GeyserImpl.getInstance().getLogger().isDebug()) {
                     GeyserImpl.getInstance()
                        .getLogger()
                        .info(
                           "The remote resource pack from "
                              + url
                              + " contains a manifest.json file at the root of the zip file. This may not work for remote packs, and could cause Bedrock clients to fall back to request the pack from the server. Please put the pack file in a subfolder, and provide that zip in the URL."
                        );
                  }
               } catch (IOException var9) {
                  throw new IllegalArgumentException(GeyserLocale.getLocaleStringLog("geyser.resource_pack.broken", url), var9);
               }

               return new GeyserPathPackCodec(path);
            }
         }
      );
   }

   public static void clear() {
      if (Registries.RESOURCE_PACKS.loaded()) {
         ((Map)Registries.RESOURCE_PACKS.get()).clear();
      }

      CACHED_FAILED_PACKS.invalidateAll();
   }

   public static void cleanupRemotePacks() {
      File cacheFolder = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("cache").resolve("remote_packs").toFile();
      if (cacheFolder.exists()) {
         int count = 0;
         long expireTime = 3600000L;

         for (File cachedPack : Objects.requireNonNull(cacheFolder.listFiles())) {
            if (cachedPack.lastModified() < System.currentTimeMillis() - 3600000L) {
               cachedPack.delete();
               count++;
            }
         }

         if (count > 0) {
            GeyserImpl.getInstance().getLogger().debug(String.format("Removed %d cached resource pack files as they are no longer in use!", count));
         }
      }
   }
}
