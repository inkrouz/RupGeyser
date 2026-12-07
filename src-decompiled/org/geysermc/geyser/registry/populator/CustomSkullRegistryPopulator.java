package org.geysermc.geyser.registry.populator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomSkullsEvent;
import org.geysermc.geyser.configuration.GeyserCustomSkullConfiguration;
import org.geysermc.geyser.pack.SkullResourcePackManager;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.mappings.MappingsConfigReader;
import org.geysermc.geyser.registry.mappings.MappingsType;
import org.geysermc.geyser.registry.type.CustomSkull;
import org.geysermc.geyser.skin.SkinProvider;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.util.FileUtils;
import org.geysermc.geyser.util.JsonUtils;
import org.geysermc.mcprotocollib.auth.texture.Texture;
import org.geysermc.mcprotocollib.auth.texture.TextureType;
import org.geysermc.mcprotocollib.auth.util.TextureUrlChecker;

public class CustomSkullRegistryPopulator {
   private static final Pattern SKULL_HASH_PATTERN = Pattern.compile("^[a-fA-F0-9]+$");

   public static void populate() {
      SkullResourcePackManager.SKULL_SKINS.clear();
      BlockRegistries.CUSTOM_SKULLS.set(Object2ObjectMaps.emptyMap());
      if (GeyserImpl.getInstance().config().gameplay().enableCustomContent()) {
         try {
            GeyserBootstrap bootstrap = GeyserImpl.getInstance().getBootstrap();
            File skullConfigFile = bootstrap.getConfigFolder().resolve("custom-skulls.yml").toFile();
            if (skullConfigFile.exists()) {
               GeyserCustomSkullConfiguration skullConfig = FileUtils.loadConfig(skullConfigFile, GeyserCustomSkullConfiguration.class);
               tryMigrateLegacyConfigToMappingsFile(skullConfig, skullConfigFile);
            }
         } catch (IOException var5) {
            GeyserImpl.getInstance().getLogger().severe(GeyserLocale.getLocaleStringLog("geyser.config.failed"), var5);
         }

         BlockRegistries.CUSTOM_SKULLS.set(new Object2ObjectOpenHashMap<>());
         final List<String> profiles = new ArrayList<>();
         final List<String> usernames = new ArrayList<>();
         final List<String> uuids = new ArrayList<>();
         final List<String> skinHashes = new ArrayList<>();
         GeyserDefineCustomSkullsEvent event = new GeyserDefineCustomSkullsEvent() {
            @Override
            public void register(@NonNull String texture, @NonNull GeyserDefineCustomSkullsEvent.SkullTextureType type) {
               List<String> textures = switch (type) {
                  case USERNAME -> usernames;
                  case UUID -> uuids;
                  case PROFILE -> profiles;
                  case SKIN_HASH -> skinHashes;
               };
               if (textures.contains(texture)) {
                  GeyserImpl.getInstance().getLogger().warning("Not adding texture " + texture + " for skull texture type " + type + " twice!");
               } else {
                  textures.add(texture);
               }
            }
         };
         MappingsConfigReader.loadCustomMappingsFromJson(MappingsType.SKULLS, (type, textures) -> textures.forEach(texture -> event.register(texture, type)));
         GeyserImpl.getInstance().getEventBus().fire(event);
         usernames.forEach(username -> {
            String profile = getProfileFromUsername(username);
            if (profile != null) {
               String skinHash = getSkinHash(profile);
               if (skinHash != null) {
                  skinHashes.add(skinHash);
               }
            }
         });
         uuids.forEach(uuid -> {
            String profile = getProfileFromUuid(uuid);
            if (profile != null) {
               String skinHash = getSkinHash(profile);
               if (skinHash != null) {
                  skinHashes.add(skinHash);
               }
            }
         });
         profiles.forEach(profile -> {
            String skinHash = getSkinHash(profile);
            if (skinHash != null) {
               skinHashes.add(skinHash);
            }
         });
         skinHashes.forEach(
            skinHash -> {
               if (!SKULL_HASH_PATTERN.matcher(skinHash).matches()) {
                  GeyserImpl.getInstance()
                     .getLogger()
                     .error("Skin hash " + skinHash + " does not match required format ^[a-fA-F0-9]+$ and will not be added as a custom block.");
               } else {
                  try {
                     SkullResourcePackManager.cacheSkullSkin(skinHash);
                     BlockRegistries.CUSTOM_SKULLS.register(skinHash, new CustomSkull(skinHash));
                  } catch (IOException var2x) {
                     GeyserImpl.getInstance()
                        .getLogger()
                        .error("Failed to cache skin for skull texture " + skinHash + " This skull will not be added as a custom block.", var2x);
                  }
               }
            }
         );
         if (!BlockRegistries.CUSTOM_SKULLS.get().isEmpty()) {
            GeyserImpl.getInstance().getLogger().info("Registered " + BlockRegistries.CUSTOM_SKULLS.get().size() + " custom skulls as custom blocks.");
         }
      }
   }

   @Nullable
   private static String getSkinHash(String profile) {
      String hash = loadHashFromJson(profile);
      if (hash == null) {
         GeyserImpl.getInstance().getLogger().warning("Skull texture " + profile + " contained no valid skins and will not be added as a custom block.");
         return null;
      } else {
         return hash;
      }
   }

   @Nullable
   private static String getProfileFromUsername(String username) {
      try {
         return SkinProvider.requestTexturesFromUsername(username).get();
      } catch (ExecutionException | InterruptedException var2) {
         GeyserImpl.getInstance()
            .getLogger()
            .error("Unable to request skull textures for " + username + " This skull will not be added as a custom block.", var2);
         return null;
      }
   }

   @Nullable
   private static String getProfileFromUuid(String uuid) {
      try {
         UUID parsed = UUID.fromString(uuid);
         return SkinProvider.requestTexturesFromUUID(parsed).get();
      } catch (ExecutionException | InterruptedException var2) {
         GeyserImpl.getInstance().getLogger().error("Unable to request skull textures for " + uuid + " This skull will not be added as a custom block.", var2);
         return null;
      } catch (IllegalArgumentException var3) {
         GeyserImpl.getInstance().getLogger().error("Invalid skull uuid " + uuid + " This skull will not be added as a custom block.");
         return null;
      }
   }

   @Nullable
   public static String loadHashFromJson(String encodedJson) {
      JsonObject skinObject;
      try {
         skinObject = JsonUtils.parseJson(new String(Base64.getDecoder().decode(encodedJson), StandardCharsets.UTF_8));
      } catch (IllegalArgumentException var6) {
         GeyserImpl.getInstance().getLogger().warning("Invalid base64 encoded profile!");
         return null;
      }

      CustomSkullRegistryPopulator.MinimalTexturesPayload result;
      try {
         result = (CustomSkullRegistryPopulator.MinimalTexturesPayload)GeyserImpl.GSON
            .fromJson(skinObject, CustomSkullRegistryPopulator.MinimalTexturesPayload.class);
      } catch (Exception var5) {
         GeyserImpl.getInstance().getLogger().error("Could not decode texture payload!", var5);
         return null;
      }

      if (result != null && result.textures != null) {
         for (Texture texture : result.textures.values()) {
            if (!TextureUrlChecker.isAllowedTextureDomain(texture.getURL())) {
               GeyserImpl.getInstance().getLogger().warning("Textures payload has been tampered with! (non-whitelisted domain)!");
               return null;
            }
         }

         Texture skin = result.textures.get(TextureType.SKIN);
         if (skin == null) {
            GeyserImpl.getInstance().getLogger().warning("Textures payload contains no skin!");
            return null;
         } else {
            return skin.getHash();
         }
      } else {
         return null;
      }
   }

   private static void tryMigrateLegacyConfigToMappingsFile(GeyserCustomSkullConfiguration configuration, File legacyPath) {
      if (configuration.isEmpty()) {
         GeyserImpl.getInstance().getLogger().info("Not migrating legacy custom-skulls.yml file because it was empty");
         if (!legacyPath.delete()) {
            GeyserImpl.getInstance().getLogger().error("Failed to delete legacy custom-skulls.yml file!");
         }
      } else {
         JsonObject mappingsFile = new JsonObject();
         mappingsFile.addProperty("format_version", 1);
         JsonObject skulls = new JsonObject();
         skulls.add("username", stringsToArray(configuration.getPlayerUsernames()));
         skulls.add("uuid", stringsToArray(configuration.getPlayerUUIDs()));
         skulls.add("profile", stringsToArray(configuration.getPlayerProfiles()));
         skulls.add("skin_hash", stringsToArray(configuration.getPlayerSkinHashes()));
         mappingsFile.add("skulls", skulls);
         Gson gson = new GsonBuilder().setPrettyPrinting().create();
         MappingsConfigReader.getCustomMappingsDirectoryAndEnsureItExists()
            .ifPresentOrElse(
               mappingsDirectory -> {
                  Path destination = mappingsDirectory.resolve("migrated-custom-skulls.json");
                  if (Files.exists(destination)) {
                     GeyserImpl.getInstance()
                        .getLogger()
                        .warning(
                           "Not migrating legacy custom-skulls.yml file because the destination (\"custom_mappings/migrated-custom-skulls.json\") already exists!"
                        );
                  } else {
                     GeyserImpl.getInstance().getLogger().info("Migrating legacy custom-skulls.yml file to \"custom_mappings/migrated-custom-skulls.json\"...");

                     try {
                        Files.writeString(destination, gson.toJson(mappingsFile));
                     } catch (IOException var6) {
                        GeyserImpl.getInstance().getLogger().error("Failed to migrate legacy custom-skulls.yml file!", var6);
                        return;
                     }

                     if (!legacyPath.delete()) {
                        GeyserImpl.getInstance().getLogger().error("Failed to delete legacy custom-skulls.yml file!");
                     }
                  }
               },
               () -> GeyserImpl.getInstance().getLogger().error("Not migrating legacy custom-skulls.yml file because the mappings directory does not exist")
            );
      }
   }

   private static JsonArray stringsToArray(List<String> strings) {
      JsonArray array = new JsonArray();
      strings.forEach(array::add);
      return array;
   }

   private static class MinimalTexturesPayload {
      public Map<TextureType, Texture> textures;
   }
}
