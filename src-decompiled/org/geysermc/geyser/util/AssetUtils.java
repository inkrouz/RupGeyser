package org.geysermc.geyser.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.zip.ZipFile;
import lombok.Generated;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.text.GeyserLocale;

public final class AssetUtils {
   private static final String CLIENT_JAR_HASH_FILE = "client_jar.hash";
   private static final Map<String, AssetUtils.Asset> ASSET_MAP = new HashMap<>();
   private static AssetUtils.VersionDownload CLIENT_JAR_INFO;
   private static final Queue<AssetUtils.ClientJarTask> CLIENT_JAR_TASKS = new ArrayDeque<>();
   private static boolean FORCE_DOWNLOAD_JAR = false;

   public static AssetUtils.Asset getAsset(String name) {
      return ASSET_MAP.get(name);
   }

   public static boolean isAssetKnown(String name) {
      return ASSET_MAP.containsKey(name);
   }

   public static void addTask(boolean required, AssetUtils.ClientJarTask task) {
      CLIENT_JAR_TASKS.add(task);
      FORCE_DOWNLOAD_JAR |= required;
   }

   public static CompletableFuture<Void> generateAssetCache() {
      return CompletableFuture.supplyAsync(
         () -> {
            try {
               AssetUtils.VersionManifest versionManifest = (AssetUtils.VersionManifest)GeyserImpl.GSON
                  .fromJson(WebUtils.getBody("https://launchermeta.mojang.com/mc/game/version_manifest.json"), AssetUtils.VersionManifest.class);
               String latestInfoURL = "";

               for (AssetUtils.Version version : versionManifest.getVersions()) {
                  if (version.getId().equals(GameProtocol.getJavaMinecraftVersion())) {
                     latestInfoURL = version.getUrl();
                     break;
                  }
               }

               if (latestInfoURL.isEmpty()) {
                  throw new Exception(GeyserLocale.getLocaleStringLog("geyser.locale.fail.latest_version"));
               }

               AssetUtils.VersionInfo versionInfo = (AssetUtils.VersionInfo)GeyserImpl.GSON
                  .fromJson(WebUtils.getBody(latestInfoURL), AssetUtils.VersionInfo.class);
               GeyserImpl.getInstance().getLogger().debug(versionInfo.getDownloads());
               CLIENT_JAR_INFO = versionInfo.getDownloads().get("client");
               GeyserImpl.getInstance().getLogger().debug(CLIENT_JAR_INFO);
               JsonObject assets = ((JsonObject)new JsonParser().parse(WebUtils.getBody(versionInfo.getAssetIndex().getUrl()))).getAsJsonObject("objects");

               for (Entry<String, JsonElement> entry : assets.entrySet()) {
                  if (entry.getKey().startsWith("minecraft/lang/")) {
                     AssetUtils.Asset asset = (AssetUtils.Asset)GeyserImpl.GSON.fromJson(entry.getValue(), AssetUtils.Asset.class);
                     ASSET_MAP.put(entry.getKey(), asset);
                  }
               }
            } catch (Exception var7) {
               GeyserImpl.getInstance()
                  .getLogger()
                  .error(
                     GeyserLocale.getLocaleStringLog("geyser.locale.fail.asset_cache", !var7.getMessage().isEmpty() ? var7.getMessage() : var7.getStackTrace())
                  );
            }

            return null;
         }
      );
   }

   public static void downloadAndRunClientJarTasks() {
      if (CLIENT_JAR_INFO == null) {
         GeyserImpl.getInstance().getLogger().debug("Skipping en_US hash check as client jar is null.");
      } else {
         if (!FORCE_DOWNLOAD_JAR) {
            String curHash = null;

            try {
               File hashFile = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("cache").resolve("client_jar.hash").toFile();
               if (hashFile.exists()) {
                  try (BufferedReader br = new BufferedReader(new FileReader(hashFile))) {
                     curHash = br.readLine().trim();
                  }
               }
            } catch (IOException var10) {
            }

            String targetHash = CLIENT_JAR_INFO.getSha1();
            if (targetHash.equals(curHash)) {
               AssetUtils.ClientJarTask task;
               while ((task = CLIENT_JAR_TASKS.poll()) != null) {
                  task.whenDone.run();
               }

               return;
            }
         }

         try {
            GeyserImpl.getInstance().getLogger().info(GeyserLocale.getLocaleStringLog("geyser.locale.download.en_us"));
            GeyserImpl.getInstance().getLogger().debug("Download URL: " + CLIENT_JAR_INFO.getUrl());
            Path tmpFilePath = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("tmp_locale.jar");
            WebUtils.downloadFile(CLIENT_JAR_INFO.getUrl(), tmpFilePath.toString());

            AssetUtils.ClientJarTask task;
            try (ZipFile localeJar = new ZipFile(tmpFilePath.toString())) {
               while ((task = CLIENT_JAR_TASKS.poll()) != null) {
                  try (InputStream fileStream = localeJar.getInputStream(localeJar.getEntry(task.asset))) {
                     task.ifNewDownload.accept(fileStream);
                     task.whenDone.run();
                  }
               }
            }

            Path cache = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("cache");
            Files.createDirectories(cache);
            FileUtils.writeFile(cache.resolve("client_jar.hash").toString(), CLIENT_JAR_INFO.getSha1().toCharArray());
            Files.delete(tmpFilePath);
            GeyserImpl.getInstance().getLogger().info(GeyserLocale.getLocaleStringLog("geyser.locale.download.en_us.done"));
         } catch (Exception var13) {
            GeyserImpl.getInstance().getLogger().error(GeyserLocale.getLocaleStringLog("geyser.locale.fail.en_us"), var13);
         }
      }
   }

   public static void saveFile(Path location, InputStream fileStream) throws IOException {
      try (OutputStream outStream = Files.newOutputStream(location)) {
         fileStream.transferTo(outStream);
      }
   }

   private AssetUtils() {
   }

   public static class Asset {
      @SerializedName("hash")
      private String hash;
      @SerializedName("size")
      private int size;

      @Generated
      public String getHash() {
         return this.hash;
      }

      @Generated
      public int getSize() {
         return this.size;
      }
   }

   static class AssetIndex {
      @SerializedName("id")
      private String id;
      @SerializedName("sha1")
      private String sha1;
      @SerializedName("size")
      private int size;
      @SerializedName("totalSize")
      private int totalSize;
      @SerializedName("url")
      private String url;

      @Generated
      public String getId() {
         return this.id;
      }

      @Generated
      public String getSha1() {
         return this.sha1;
      }

      @Generated
      public int getSize() {
         return this.size;
      }

      @Generated
      public int getTotalSize() {
         return this.totalSize;
      }

      @Generated
      public String getUrl() {
         return this.url;
      }
   }

   public static record ClientJarTask(String asset, AssetUtils.InputStreamConsumer ifNewDownload, Runnable whenDone) {
   }

   @FunctionalInterface
   public interface InputStreamConsumer {
      void accept(InputStream stream) throws IOException;
   }

   static class LatestVersion {
      @SerializedName("release")
      private String release;
      @SerializedName("snapshot")
      private String snapshot;

      @Generated
      public String getRelease() {
         return this.release;
      }

      @Generated
      public String getSnapshot() {
         return this.snapshot;
      }
   }

   static class Version {
      @SerializedName("id")
      private String id;
      @SerializedName("type")
      private String type;
      @SerializedName("url")
      private String url;
      @SerializedName("time")
      private String time;
      @SerializedName("releaseTime")
      private String releaseTime;

      @Generated
      public String getId() {
         return this.id;
      }

      @Generated
      public String getType() {
         return this.type;
      }

      @Generated
      public String getUrl() {
         return this.url;
      }

      @Generated
      public String getTime() {
         return this.time;
      }

      @Generated
      public String getReleaseTime() {
         return this.releaseTime;
      }
   }

   static class VersionDownload {
      @SerializedName("sha1")
      private String sha1;
      @SerializedName("size")
      private int size;
      @SerializedName("url")
      private String url;

      @Override
      public String toString() {
         return "VersionDownload{sha1='" + this.sha1 + "', size=" + this.size + ", url='" + this.url + "'}";
      }

      @Generated
      public String getSha1() {
         return this.sha1;
      }

      @Generated
      public int getSize() {
         return this.size;
      }

      @Generated
      public String getUrl() {
         return this.url;
      }
   }

   static class VersionInfo {
      @SerializedName("id")
      private String id;
      @SerializedName("type")
      private String type;
      @SerializedName("time")
      private String time;
      @SerializedName("releaseTime")
      private String releaseTime;
      @SerializedName("assetIndex")
      private AssetUtils.AssetIndex assetIndex;
      @SerializedName("downloads")
      private Map<String, AssetUtils.VersionDownload> downloads;

      @Generated
      public String getId() {
         return this.id;
      }

      @Generated
      public String getType() {
         return this.type;
      }

      @Generated
      public String getTime() {
         return this.time;
      }

      @Generated
      public String getReleaseTime() {
         return this.releaseTime;
      }

      @Generated
      public AssetUtils.AssetIndex getAssetIndex() {
         return this.assetIndex;
      }

      @Generated
      public Map<String, AssetUtils.VersionDownload> getDownloads() {
         return this.downloads;
      }
   }

   static class VersionManifest {
      @SerializedName("latest")
      private AssetUtils.LatestVersion latestVersion;
      @SerializedName("versions")
      private List<AssetUtils.Version> versions;

      @Generated
      public AssetUtils.LatestVersion getLatestVersion() {
         return this.latestVersion;
      }

      @Generated
      public List<AssetUtils.Version> getVersions() {
         return this.versions;
      }
   }
}
