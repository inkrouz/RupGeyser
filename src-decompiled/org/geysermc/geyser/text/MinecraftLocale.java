package org.geysermc.geyser.text;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.util.AssetUtils;
import org.geysermc.geyser.util.FileUtils;
import org.geysermc.geyser.util.JsonUtils;
import org.geysermc.geyser.util.WebUtils;

public class MinecraftLocale {
   public static final Map<String, Map<String, String>> LOCALE_MAPPINGS = new HashMap<>();
   private static final List<String> REMOVED_KEYS = new ArrayList<>();
   private static final Map<String, String> REPLACED_KEYS = new HashMap<>();
   private static final boolean IN_INSTANCE = GeyserImpl.getInstance() != null;
   private static final Path LOCALE_FOLDER = IN_INSTANCE ? GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("locales") : null;
   private static final Path DEPRECATED = LOCALE_FOLDER == null ? null : getPath("deprecated");

   public static void ensureEN_US() {
      Path localeFile = getPath("en_us");
      AssetUtils.addTask(
         !Files.exists(localeFile),
         new AssetUtils.ClientJarTask("assets/minecraft/lang/en_us.json", stream -> AssetUtils.saveFile(localeFile, stream), () -> loadLocale("en_us"))
      );
   }

   public static void downloadDeprecations() {
      if (!loadDeprecations()) {
         AssetUtils.addTask(
            !Files.exists(DEPRECATED),
            new AssetUtils.ClientJarTask("assets/minecraft/lang/deprecated.json", stream -> AssetUtils.saveFile(DEPRECATED, stream), () -> {
               if (!loadDeprecations()) {
                  GeyserImpl.getInstance().getLogger().warning("Failed to load deprecated locale file: it doesn't exist?");
               }
            })
         );
      }
   }

   public static void downloadAndLoadLocale(String locale) {
      locale = locale.toLowerCase(Locale.ROOT);
      if (isLocaleLoaded(locale)) {
         GeyserImpl.getInstance().getLogger().debug("Locale already loaded: " + locale);
      } else {
         if (locale.equals("nb_no")) {
            locale = "no_no";
         }

         if (!AssetUtils.isAssetKnown("minecraft/lang/" + locale + ".json") && !locale.equals("en_us")) {
            if (loadLocale(locale)) {
               GeyserImpl.getInstance().getLogger().debug("Loaded locale locally while not being in asset map: " + locale);
            } else {
               GeyserImpl.getInstance().getLogger().warning(GeyserLocale.getLocaleStringLog("geyser.locale.fail.invalid", locale));
            }
         } else {
            GeyserImpl.getInstance().getLogger().debug("Downloading and loading locale: " + locale);
            downloadLocale(locale);
            if (!loadLocale(locale)) {
               GeyserImpl.getInstance().getLogger().warning(GeyserLocale.getLocaleStringLog("geyser.locale.fail.missing", locale));
            }
         }
      }
   }

   private static void downloadLocale(String locale) {
      if (!locale.equals("en_us")) {
         Path localeFile = getPath(locale);
         if (Files.exists(localeFile)) {
            String curHash = byteArrayToHexString(FileUtils.calculateSHA1(localeFile));
            String targetHash = AssetUtils.getAsset("minecraft/lang/" + locale + ".json").getHash();
            if (curHash.equals(targetHash)) {
               GeyserImpl.getInstance().getLogger().debug("Locale already downloaded and up-to date: " + locale);
               return;
            }

            GeyserImpl.getInstance().getLogger().debug("Locale out of date; re-downloading: " + locale);
         }

         try {
            String hash = AssetUtils.getAsset("minecraft/lang/" + locale + ".json").getHash();
            WebUtils.downloadFile("https://resources.download.minecraft.net/" + hash.substring(0, 2) + "/" + hash, localeFile.toString());
         } catch (Exception var4) {
            GeyserImpl.getInstance().getLogger().error("Unable to download locale file hash", var4);
         }
      }
   }

   private static Path getPath(String locale) {
      return LOCALE_FOLDER.resolve(locale + ".json");
   }

   private static boolean loadLocale(String locale) {
      String lowercaseLocale = locale.toLowerCase(Locale.ROOT);
      Path localeFile = getPath(lowercaseLocale);
      Path localeOverride = getPath("overrides/" + lowercaseLocale);
      if (lowercaseLocale.equals("no_no")) {
         lowercaseLocale = "nb_no";
      }

      Map<String, String> langMap = new HashMap<>();
      if (Files.exists(localeFile) && Files.isReadable(localeFile)) {
         langMap.putAll(parseLangFile(localeFile, lowercaseLocale));
      }

      if (Files.exists(localeOverride) && Files.isReadable(localeOverride)) {
         langMap.putAll(parseLangFile(localeOverride, lowercaseLocale));
      }

      if (!langMap.isEmpty()) {
         LOCALE_MAPPINGS.put(lowercaseLocale, langMap);
         return true;
      } else {
         return false;
      }
   }

   private static boolean loadDeprecations() {
      if (Files.exists(DEPRECATED) && Files.isReadable(DEPRECATED)) {
         try {
            boolean var12;
            try (InputStream localeStream = Files.newInputStream(DEPRECATED, StandardOpenOption.READ)) {
               JsonObject localeObj = JsonUtils.fromJson(localeStream);
               JsonElement removed = localeObj.get("removed");
               if (removed.isJsonArray()) {
                  for (JsonElement removedElement : removed.getAsJsonArray()) {
                     REMOVED_KEYS.add(removedElement.getAsString());
                  }
               }

               JsonElement renamed = localeObj.get("renamed");
               if (renamed.isJsonObject()) {
                  for (Entry<String, JsonElement> renamedElement : renamed.getAsJsonObject().entrySet()) {
                     REPLACED_KEYS.put(renamedElement.getKey(), renamedElement.getValue().getAsString());
                  }
               }

               var12 = true;
            }

            return var12;
         } catch (FileNotFoundException var8) {
            throw new AssertionError(GeyserLocale.getLocaleStringLog("geyser.locale.fail.file", DEPRECATED, var8.getMessage()));
         } catch (Exception var9) {
            throw new AssertionError(GeyserLocale.getLocaleStringLog("geyser.locale.fail.json", DEPRECATED), var9);
         }
      } else {
         return false;
      }
   }

   public static Map<String, String> parseLangFile(Path localeFile, String locale) {
      try {
         Object var11;
         try (InputStream localeStream = Files.newInputStream(localeFile, StandardOpenOption.READ)) {
            JsonObject localeObj = JsonUtils.fromJson(localeStream);
            Map<String, String> langMap = new HashMap<>();

            for (Entry<String, JsonElement> entry : localeObj.entrySet()) {
               if (!REMOVED_KEYS.contains(entry.getKey())) {
                  langMap.put(REPLACED_KEYS.getOrDefault(entry.getKey(), entry.getKey()), entry.getValue().getAsString());
               }
            }

            var11 = langMap;
         }

         return (Map<String, String>)var11;
      } catch (FileNotFoundException var9) {
         throw new AssertionError(GeyserLocale.getLocaleStringLog("geyser.locale.fail.file", locale, var9.getMessage()));
      } catch (Exception var10) {
         throw new AssertionError(GeyserLocale.getLocaleStringLog("geyser.locale.fail.json", locale), var10);
      }
   }

   public static String getLocaleString(String messageText, String locale) {
      String translated = getLocaleStringIfPresent(messageText, locale);
      if (translated == null) {
         GeyserImpl.getInstance().getLogger().debug("MISSING JAVA TRANSLATION STRING: " + messageText);
         return messageText;
      } else {
         return translated;
      }
   }

   @Nullable
   public static String getLocaleStringIfPresent(String messageText, String locale) {
      Map<String, String> localeStrings = LOCALE_MAPPINGS.get(locale.toLowerCase(Locale.ROOT));
      if (localeStrings != null) {
         String translated = localeStrings.get(messageText);
         if (translated != null) {
            return translated;
         }
      }

      localeStrings = LOCALE_MAPPINGS.get("en_us");
      return localeStrings != null ? localeStrings.get(messageText) : null;
   }

   public static boolean isLocaleLoaded(String locale) {
      return LOCALE_MAPPINGS.containsKey(locale.toLowerCase(Locale.ROOT));
   }

   private static String byteArrayToHexString(byte[] b) {
      StringBuilder result = new StringBuilder();

      for (byte value : b) {
         result.append(Integer.toString((value & 255) + 256, 16).substring(1));
      }

      return result.toString();
   }

   static {
      if (IN_INSTANCE) {
         try {
            Files.createDirectories(LOCALE_FOLDER);
            Files.createDirectories(LOCALE_FOLDER.resolve("overrides"));
         } catch (IOException var1) {
            throw new RuntimeException("Unable to create locale folders! " + var1.getMessage());
         }
      }
   }
}
