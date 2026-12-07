package org.geysermc.geyser.skin;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import javax.imageio.ImageIO;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.skin.ImageData;
import org.cloudburstmc.protocol.bedrock.data.skin.SerializedSkin;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.bedrock.SessionSkinApplyEvent;
import org.geysermc.geyser.api.network.AuthType;
import org.geysermc.geyser.api.skin.Cape;
import org.geysermc.geyser.api.skin.Skin;
import org.geysermc.geyser.api.skin.SkinData;
import org.geysermc.geyser.api.skin.SkinGeometry;
import org.geysermc.geyser.entity.type.player.AvatarEntity;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.bytes.ByteArrays;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.util.FileUtils;
import org.geysermc.geyser.util.WebUtils;
import org.geysermc.mcprotocollib.auth.util.TextureUrlChecker;

public class SkinProvider {
   private static ExecutorService EXECUTOR_SERVICE;
   static final Skin EMPTY_SKIN;
   static final BufferedImage EMPTY_SKIN_IMAGE = new BufferedImage(64, 64, 2);
   static final Cape EMPTY_CAPE = new Cape("", "no-cape", ByteArrays.EMPTY_ARRAY, true);
   private static final Cache<String, Cape> CACHED_JAVA_CAPES = CacheBuilder.newBuilder().expireAfterAccess(1L, TimeUnit.HOURS).build();
   private static final Cache<String, Skin> CACHED_JAVA_SKINS = CacheBuilder.newBuilder().expireAfterAccess(1L, TimeUnit.HOURS).build();
   private static final Cache<String, Cape> CACHED_BEDROCK_CAPES = CacheBuilder.newBuilder().expireAfterAccess(1L, TimeUnit.HOURS).build();
   private static final Cache<String, Skin> CACHED_BEDROCK_SKINS = CacheBuilder.newBuilder().expireAfterAccess(1L, TimeUnit.HOURS).build();
   private static final Map<String, CompletableFuture<Cape>> requestedCapes = new ConcurrentHashMap<>();
   private static final Map<String, CompletableFuture<Skin>> requestedSkins = new ConcurrentHashMap<>();
   private static final Map<UUID, SkinGeometry> cachedGeometry = new ConcurrentHashMap<>();
   private static final Predicate<UUID> IS_NPC = uuid -> uuid.version() == 2;
   static final SkinGeometry SKULL_GEOMETRY;
   static final SkinGeometry WEARING_CUSTOM_SKULL;
   static final SkinGeometry WEARING_CUSTOM_SKULL_SLIM;
   public static final SerializedSkin EMPTY_SERIALIZED_SKIN;
   private static final byte[] SKIN_MASK = Base64.getDecoder()
      .decode(
         "AP//AAAAAAAA//8AAAAAAAD//wAAAAAAAP//AAAAAAAA//8AAAAAAAD//wAAAAAAAP//AAAAAAAA//8AAAAAAP////8AAAAA/////wAAAAD/////AAAAAP////8AAAAA/////wAAAAD/////AAAAAP////8AAAAA/////wAAAADwD/D/D/8AAPAP8P8P/wAA8A/w/w//AADwD/D/D/8AAP///////w8A////////DwD///////8PAP///////w8A////////DwD///////8PAP///////w8A////////DwD///////8PAP///////w8A////////DwD///////8PAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAADwD/APAAAAAPAP8A8AAAAA8A/wDwAAAADwD/APAAAAAP////8AAAAA/////wAAAAD/////AAAAAP////8AAAAA/////wAAAAD/////AAAAAP////8AAAAA/////wAAAAD/////AAAAAP////8AAAAA/////wAAAAD/////AAA="
      );
   private static final byte[] SKIN_MASK_LEGACY = Base64.getDecoder()
      .decode(
         "AP//AAAAAAAA//8AAAAAAAD//wAAAAAAAP//AAAAAAAA//8AAAAAAAD//wAAAAAAAP//AAAAAAAA//8AAAAAAP////8AAAAA/////wAAAAD/////AAAAAP////8AAAAA/////wAAAAD/////AAAAAP////8AAAAA/////wAAAADwD/D/D/APAPAP8P8P8A8A8A/w/w/wDwDwD/D/D/APAP////////8A/////////wD/////////AP////////8A/////////wD/////////AP////////8A/////////wD/////////AP////////8A/////////wD/////////AA=="
      );

   public static ExecutorService getExecutorService() {
      if (EXECUTOR_SERVICE == null) {
         EXECUTOR_SERVICE = Executors.newFixedThreadPool(14);
      }

      return EXECUTOR_SERVICE;
   }

   public static void shutdown() {
      if (EXECUTOR_SERVICE != null) {
         EXECUTOR_SERVICE.shutdown();
         EXECUTOR_SERVICE = null;
      }
   }

   public static void registerCacheImageTask(GeyserImpl geyser) {
      if (geyser.config().advanced().cacheImages() > 0) {
         geyser.getScheduledThread().scheduleAtFixedRate(() -> {
            File cacheFolder = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("cache").resolve("images").toFile();
            if (cacheFolder.exists()) {
               int count = 0;
               long expireTime = (long)GeyserImpl.getInstance().config().advanced().cacheImages() * 86400000L;

               for (File imageFile : Objects.requireNonNull(cacheFolder.listFiles())) {
                  if (imageFile.lastModified() < System.currentTimeMillis() - expireTime) {
                     imageFile.delete();
                     count++;
                  }
               }

               if (count > 0) {
                  GeyserImpl.getInstance().getLogger().debug(String.format("Removed %d cached image files as they have expired", count));
               }
            }
         }, 10L, 1L, TimeUnit.DAYS);
      }
   }

   static Skin getCachedSkin(String skinUrl) {
      return (Skin)CACHED_JAVA_SKINS.getIfPresent(skinUrl);
   }

   public static SkinData determineFallbackSkinData(UUID uuid) {
      Skin skin = null;
      Cape cape = null;
      SkinGeometry geometry = SkinGeometry.WIDE;
      if (GeyserImpl.getInstance().config().java().authType() != AuthType.ONLINE) {
         GeyserSession session = GeyserImpl.getInstance().connectionByUuid(uuid);
         if (session != null) {
            String skinId = session.getClientData().getSkinId();
            skin = (Skin)CACHED_BEDROCK_SKINS.getIfPresent(skinId);
            String capeId = session.getClientData().getCapeId();
            cape = (Cape)CACHED_BEDROCK_CAPES.getIfPresent(capeId);
            geometry = cachedGeometry.getOrDefault(uuid, geometry);
         }
      }

      if (skin == null) {
         ProvidedSkins.ProvidedSkin providedSkin = ProvidedSkins.getDefaultPlayerSkin(uuid);
         skin = providedSkin.getData();
         geometry = providedSkin.isSlim() ? SkinGeometry.SLIM : SkinGeometry.WIDE;
      }

      if (cape == null) {
         cape = EMPTY_CAPE;
      }

      return new SkinData(skin, cape, geometry);
   }

   @NonNull
   private static Cape getCachedBedrockCape(UUID uuid) {
      GeyserSession session = GeyserImpl.getInstance().connectionByUuid(uuid);
      if (session != null) {
         String capeId = session.getClientData().getCapeId();
         Cape bedrockCape = (Cape)CACHED_BEDROCK_CAPES.getIfPresent(capeId);
         if (bedrockCape != null) {
            return bedrockCape;
         }
      }

      return EMPTY_CAPE;
   }

   @Nullable
   static Cape getCachedCape(String capeUrl) {
      return capeUrl == null ? null : (Cape)CACHED_JAVA_CAPES.getIfPresent(capeUrl);
   }

   static CompletableFuture<SkinData> requestSkinData(AvatarEntity entity, GeyserSession session) {
      SkinManager.GameProfileData data = SkinManager.GameProfileData.from(entity);
      return data == null
         ? CompletableFuture.completedFuture(determineFallbackSkinData(entity.uuid()))
         : requestSkinAndCape(entity.uuid(), data.skinUrl(), data.capeUrl())
            .thenApplyAsync(
               skinAndCape -> {
                  try {
                     Skin skin = skinAndCape.skin();
                     Cape cape = skinAndCape.cape();
                     SkinGeometry geometry = data.isSlim() ? SkinGeometry.SLIM : SkinGeometry.WIDE;
                     boolean checkForBedrock = entity.uuid().version() != 4;
                     if (cape.failed() && checkForBedrock) {
                        cape = getCachedBedrockCape(entity.uuid());
                     }

                     boolean isBedrock = GeyserImpl.getInstance().connectionByUuid(entity.uuid()) != null;
                     SkinData skinData = new SkinData(skin, cape, geometry);
                     final SkinProvider.EventSkinData eventSkinData = new SkinProvider.EventSkinData(skinData);
                     GeyserImpl.getInstance()
                        .eventBus()
                        .fire(
                           new SessionSkinApplyEvent(session, entity.getUsername(), entity.uuid(), data.isSlim(), isBedrock, skinData) {
                              @NonNull
                              @Override
                              public SkinData skinData() {
                                 return eventSkinData.skinData();
                              }

                              @Override
                              public void skin(@NonNull Skin newSkin) {
                                 eventSkinData.skinData(
                                    new SkinData(Objects.requireNonNull(newSkin), eventSkinData.skinData().cape(), eventSkinData.skinData().geometry())
                                 );
                              }

                              @Override
                              public void cape(@NonNull Cape newCape) {
                                 eventSkinData.skinData(
                                    new SkinData(eventSkinData.skinData().skin(), Objects.requireNonNull(newCape), eventSkinData.skinData().geometry())
                                 );
                              }

                              @Override
                              public void geometry(@NonNull SkinGeometry newGeometry) {
                                 eventSkinData.skinData(
                                    new SkinData(eventSkinData.skinData().skin(), eventSkinData.skinData().cape(), Objects.requireNonNull(newGeometry))
                                 );
                              }
                           }
                        );
                     return eventSkinData.skinData();
                  } catch (Exception var11) {
                     GeyserImpl.getInstance().getLogger().error(GeyserLocale.getLocaleStringLog("geyser.skin.fail", entity.uuid()), var11);
                     return new SkinData(skinAndCape.skin(), skinAndCape.cape(), null);
                  }
               }
            );
   }

   private static CompletableFuture<SkinProvider.SkinAndCape> requestSkinAndCape(UUID playerId, String skinUrl, String capeUrl) {
      return CompletableFuture.supplyAsync(
         () -> {
            long time = System.currentTimeMillis();
            SkinProvider.SkinAndCape skinAndCape = new SkinProvider.SkinAndCape(
               getOrDefault(requestSkin(playerId, skinUrl, false), EMPTY_SKIN, 5), getOrDefault(requestCape(capeUrl, false), EMPTY_CAPE, 5)
            );
            GeyserImpl.getInstance().getLogger().debug("Took " + (System.currentTimeMillis() - time) + "ms for " + playerId);
            return skinAndCape;
         },
         getExecutorService()
      );
   }

   static CompletableFuture<Skin> requestSkin(UUID playerId, String textureUrl, boolean newThread) {
      if (textureUrl != null && !textureUrl.isEmpty()) {
         CompletableFuture<Skin> requestedSkin = requestedSkins.get(textureUrl);
         if (requestedSkin != null) {
            return requestedSkin;
         } else {
            Skin cachedSkin = (Skin)CACHED_JAVA_SKINS.getIfPresent(textureUrl);
            if (cachedSkin != null) {
               return CompletableFuture.completedFuture(cachedSkin);
            } else {
               CompletableFuture<Skin> future;
               if (newThread) {
                  future = CompletableFuture.<Skin>supplyAsync(() -> supplySkin(playerId, textureUrl), getExecutorService())
                     .whenCompleteAsync((skinx, throwable) -> {
                        CACHED_JAVA_SKINS.put(textureUrl, skinx);
                        requestedSkins.remove(textureUrl);
                     });
                  requestedSkins.put(textureUrl, future);
               } else {
                  Skin skin = supplySkin(playerId, textureUrl);
                  future = CompletableFuture.completedFuture(skin);
                  CACHED_JAVA_SKINS.put(textureUrl, skin);
               }

               return future;
            }
         }
      } else {
         return CompletableFuture.completedFuture(EMPTY_SKIN);
      }
   }

   private static CompletableFuture<Cape> requestCape(String capeUrl, boolean newThread) {
      if (capeUrl != null && !capeUrl.isEmpty()) {
         CompletableFuture<Cape> requestedCape = requestedCapes.get(capeUrl);
         if (requestedCape != null) {
            return requestedCape;
         } else {
            Cape cachedCape = (Cape)CACHED_JAVA_CAPES.getIfPresent(capeUrl);
            if (cachedCape != null) {
               return CompletableFuture.completedFuture(cachedCape);
            } else {
               CompletableFuture<Cape> future;
               if (newThread) {
                  future = CompletableFuture.<Cape>supplyAsync(() -> supplyCape(capeUrl), getExecutorService()).whenCompleteAsync((capex, throwable) -> {
                     CACHED_JAVA_CAPES.put(capeUrl, capex);
                     requestedCapes.remove(capeUrl);
                  });
                  requestedCapes.put(capeUrl, future);
               } else {
                  Cape cape = supplyCape(capeUrl);
                  future = CompletableFuture.completedFuture(cape);
                  CACHED_JAVA_CAPES.put(capeUrl, cape);
               }

               return future;
            }
         }
      } else {
         return CompletableFuture.completedFuture(EMPTY_CAPE);
      }
   }

   static void storeBedrockSkin(UUID playerID, String skinId, byte[] skinData) {
      Skin skin = new Skin(skinId, skinData);
      CACHED_BEDROCK_SKINS.put(skin.textureUrl(), skin);
   }

   static void storeBedrockCape(String capeId, byte[] capeData) {
      Cape cape = new Cape(capeId, capeId, capeData);
      CACHED_BEDROCK_CAPES.put(capeId, cape);
   }

   static void storeBedrockGeometry(UUID playerID, byte[] geometryName, byte[] geometryData) {
      SkinGeometry geometry = new SkinGeometry(new String(geometryName), new String(geometryData));
      cachedGeometry.put(playerID, geometry);
   }

   private static Skin supplySkin(UUID uuid, String textureUrl) {
      try {
         byte[] skin = requestImageData(textureUrl, false);
         return new Skin(textureUrl, skin);
      } catch (Exception var3) {
         return new Skin("empty", EMPTY_SKIN.skinData(), true);
      }
   }

   private static Cape supplyCape(String capeUrl) {
      byte[] cape = EMPTY_CAPE.capeData();

      try {
         cape = requestImageData(capeUrl, true);
      } catch (Exception var3) {
      }

      String[] urlSection = capeUrl.split("/");
      return new Cape(capeUrl, urlSection[urlSection.length - 1], cape, cape.length == 0);
   }

   public static BufferedImage requestImage(String imageUrl, boolean isCape) throws IOException {
      BufferedImage image = null;
      File imageFile = GeyserImpl.getInstance()
         .getBootstrap()
         .getConfigFolder()
         .resolve("cache")
         .resolve("images")
         .resolve(UUID.nameUUIDFromBytes(imageUrl.getBytes()) + ".png")
         .toFile();
      if (imageFile.exists()) {
         try {
            GeyserImpl.getInstance().getLogger().debug("Reading cached image from file " + imageFile.getPath() + " for " + imageUrl);
            imageFile.setLastModified(System.currentTimeMillis());
            image = ImageIO.read(imageFile);
         } catch (IOException var11) {
         }
      }

      if (image == null) {
         image = downloadImage(imageUrl);
         GeyserImpl.getInstance().getLogger().debug("Downloaded " + imageUrl);
         if (GeyserImpl.getInstance().config().advanced().cacheImages() > 0) {
            imageFile.getParentFile().mkdirs();

            try {
               ImageIO.write(image, "png", imageFile);
               GeyserImpl.getInstance().getLogger().debug("Writing cached skin to file " + imageFile.getPath() + " for " + imageUrl);
            } catch (IOException var10) {
               GeyserImpl.getInstance().getLogger().error("Failed to write cached skin to file " + imageFile.getPath() + " for " + imageUrl);
            }
         }
      }

      if (isCape) {
         if (image.getWidth() > 64 || image.getHeight() > 32) {
            BufferedImage newImage = new BufferedImage(128, 64, 2);
            Graphics g = newImage.createGraphics();
            g.drawImage(image, 0, 0, image.getWidth(), image.getHeight(), null);
            g.dispose();
            image.flush();
            image = scale(newImage, 64, 32);
         } else if (image.getWidth() < 64 || image.getHeight() < 32) {
            BufferedImage newImage = new BufferedImage(64, 32, 2);
            Graphics g = newImage.createGraphics();
            g.drawImage(image, 0, 0, image.getWidth(), image.getHeight(), null);
            g.dispose();
            image.flush();
            image = newImage;
         }
      } else {
         int height = image.getHeight();
         int width = image.getWidth();
         if (width != 64 || height != 32 && height != 64) {
            throw new IllegalStateException("Discarding incorrectly sized (" + width + "x" + height + ") skin texture from " + imageUrl);
         }

         boolean isLegacy = height == 32;
         int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
         byte[] mask = isLegacy ? SKIN_MASK_LEGACY : SKIN_MASK;

         for (int i = 0; i < pixels.length; i++) {
            if (((mask[i >> 3] & 255) >> (i & 7) & 1) != 0) {
               pixels[i] |= -16777216;
            }
         }

         image.setRGB(0, 0, width, height, pixels, 0, width);
      }

      return image;
   }

   private static byte[] requestImageData(String imageUrl, boolean isCape) throws Exception {
      BufferedImage image = requestImage(imageUrl, isCape);
      byte[] data = bufferedImageToImageData(image);
      image.flush();
      return data;
   }

   @Nullable
   public static String shorthandUUID(@Nullable UUID uuid) {
      return uuid == null ? null : uuid.toString().replace("-", "");
   }

   @Nullable
   public static UUID expandUUID(@Nullable String uuid) {
      if (uuid == null) {
         return null;
      } else {
         long mostSignificant = Long.parseUnsignedLong(uuid.substring(0, 16), 16);
         long leastSignificant = Long.parseUnsignedLong(uuid.substring(16), 16);
         return new UUID(mostSignificant, leastSignificant);
      }
   }

   public static CompletableFuture<String> requestUsernameFromUUID(UUID uuid) {
      return CompletableFuture.supplyAsync(() -> {
         try {
            JsonObject node = WebUtils.getJson("https://api.minecraftservices.com/minecraft/profile/lookup/" + shorthandUUID(uuid));
            JsonElement name = node.get("name");
            if (name == null) {
               GeyserImpl.getInstance().getLogger().debug("No username found in Mojang response for " + uuid);
               return null;
            } else {
               return name.getAsString();
            }
         } catch (Exception var3) {
            if (GeyserImpl.getInstance().config().debugMode()) {
               var3.printStackTrace();
            }

            return null;
         }
      }, getExecutorService());
   }

   public static CompletableFuture<UUID> requestUUIDFromUsername(String username) {
      return CompletableFuture.supplyAsync(() -> {
         try {
            JsonObject node = WebUtils.getJson("https://api.mojang.com/users/profiles/minecraft/" + username);
            JsonElement id = node.get("id");
            if (id == null) {
               GeyserImpl.getInstance().getLogger().debug("No UUID found in Mojang response for " + username);
               return null;
            } else {
               return expandUUID(id.getAsString());
            }
         } catch (Exception var3) {
            if (GeyserImpl.getInstance().config().debugMode()) {
               var3.printStackTrace();
            }

            return null;
         }
      }, getExecutorService());
   }

   public static CompletableFuture<String> requestTexturesFromUUID(UUID uuid) {
      return CompletableFuture.supplyAsync(() -> {
         try {
            JsonObject node = WebUtils.getJson("https://sessionserver.mojang.com/session/minecraft/profile/" + shorthandUUID(uuid));
            JsonArray properties = node.getAsJsonArray("properties");
            if (properties == null) {
               GeyserImpl.getInstance().getLogger().debug("No properties found in Mojang response for " + uuid);
               return null;
            } else {
               return properties.get(0).getAsJsonObject().get("value").getAsString();
            }
         } catch (Exception var3) {
            GeyserImpl.getInstance().getLogger().debug("Unable to request textures for " + uuid);
            if (GeyserImpl.getInstance().config().debugMode()) {
               var3.printStackTrace();
            }

            return null;
         }
      }, getExecutorService());
   }

   public static CompletableFuture<String> requestTexturesFromUsername(String username) {
      return requestUUIDFromUsername(username).thenCompose(uuid -> uuid == null ? CompletableFuture.completedFuture(null) : requestTexturesFromUUID(uuid));
   }

   private static BufferedImage downloadImage(String imageUrl) throws IOException {
      if (!TextureUrlChecker.isAllowedTextureDomain(imageUrl)) {
         return EMPTY_SKIN_IMAGE;
      } else {
         HttpURLConnection con = (HttpURLConnection)new URL(imageUrl).openConnection();
         con.setRequestProperty("User-Agent", WebUtils.getUserAgent());
         con.setConnectTimeout(10000);
         con.setReadTimeout(10000);
         BufferedImage image = ImageIO.read(con.getInputStream());
         if (image == null) {
            throw new IllegalArgumentException("Failed to read image from: %s".formatted(imageUrl));
         } else {
            return image;
         }
      }
   }

   public static BufferedImage scale(BufferedImage bufferedImage, int newWidth, int newHeight) {
      BufferedImage resized = new BufferedImage(newWidth, newHeight, 2);
      Graphics2D g2 = resized.createGraphics();
      g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      g2.drawImage(bufferedImage, 0, 0, newWidth, newHeight, null);
      g2.dispose();
      bufferedImage.flush();
      return resized;
   }

   private static int getRGBA(int index, byte[] data) {
      return (data[index] & 0xFF) << 16 | (data[index + 1] & 0xFF) << 8 | data[index + 2] & 0xFF | (data[index + 3] & 0xFF) << 24;
   }

   public static BufferedImage imageDataToBufferedImage(byte[] imageData, int imageWidth, int imageHeight) {
      BufferedImage image = new BufferedImage(imageWidth, imageHeight, 2);
      int index = 0;

      for (int y = 0; y < imageHeight; y++) {
         for (int x = 0; x < imageWidth; x++) {
            image.setRGB(x, y, getRGBA(index, imageData));
            index += 4;
         }
      }

      return image;
   }

   public static byte[] bufferedImageToImageData(BufferedImage image) {
      ByteArrayOutputStream outputStream = new ByteArrayOutputStream(image.getWidth() * 4 + image.getHeight() * 4);

      for (int y = 0; y < image.getHeight(); y++) {
         for (int x = 0; x < image.getWidth(); x++) {
            int rgba = image.getRGB(x, y);
            outputStream.write(rgba >> 16 & 0xFF);
            outputStream.write(rgba >> 8 & 0xFF);
            outputStream.write(rgba & 0xFF);
            outputStream.write(rgba >> 24 & 0xFF);
         }
      }

      return outputStream.toByteArray();
   }

   public static <T> T getOrDefault(CompletableFuture<T> future, T defaultValue, int timeoutInSeconds) {
      try {
         return future.get((long)timeoutInSeconds, TimeUnit.SECONDS);
      } catch (Exception var4) {
         return defaultValue;
      }
   }

   static {
      int pink = -524040;
      int black = -16777216;
      ByteArrayOutputStream outputStream = new ByteArrayOutputStream(16384);

      for (int y = 0; y < 64; y++) {
         for (int x = 0; x < 64; x++) {
            int rgba;
            if (y > 32) {
               rgba = x >= 32 ? -524040 : -16777216;
            } else {
               rgba = x >= 32 ? -16777216 : -524040;
            }

            outputStream.write(rgba >> 16 & 0xFF);
            outputStream.write(rgba >> 8 & 0xFF);
            outputStream.write(rgba & 0xFF);
            outputStream.write(rgba >> 24 & 0xFF);
            EMPTY_SKIN_IMAGE.setRGB(x, y, rgba);
         }
      }

      EMPTY_SKIN = new Skin("geysermc:empty", outputStream.toByteArray(), true);
      String skullData = new String(FileUtils.readAllBytes("bedrock/skin/geometry.humanoid.customskull.json"), StandardCharsets.UTF_8);
      SKULL_GEOMETRY = new SkinGeometry("{\"geometry\" :{\"default\" :\"geometry.humanoid.customskull\"}}", skullData);
      String wearingCustomSkull = new String(FileUtils.readAllBytes("bedrock/skin/geometry.humanoid.wearingCustomSkull.json"), StandardCharsets.UTF_8);
      WEARING_CUSTOM_SKULL = new SkinGeometry("{\"geometry\" :{\"default\" :\"geometry.humanoid.wearingCustomSkull\"}}", wearingCustomSkull);
      String wearingCustomSkullSlim = new String(FileUtils.readAllBytes("bedrock/skin/geometry.humanoid.wearingCustomSkullSlim.json"), StandardCharsets.UTF_8);
      WEARING_CUSTOM_SKULL_SLIM = new SkinGeometry("{\"geometry\" :{\"default\" :\"geometry.humanoid.wearingCustomSkullSlim\"}}", wearingCustomSkullSlim);
      EMPTY_SERIALIZED_SKIN = SerializedSkin.builder()
         .fullSkinId("emptyFullSkinId")
         .skinId("skinId")
         .skinData(ImageData.of(EMPTY_SKIN.skinData()))
         .capeData(ImageData.EMPTY)
         .geometryName(SkinGeometry.SLIM.geometryName())
         .geometryData(SkinGeometry.SLIM.geometryData())
         .premium(true)
         .color(new Color(0, true))
         .trusted(true)
         .profileHash("")
         .build();
   }

   public static class EventSkinData {
      private SkinData skinData;

      public EventSkinData(SkinData skinData) {
         this.skinData = skinData;
      }

      public SkinData skinData() {
         return this.skinData;
      }

      public void skinData(SkinData skinData) {
         this.skinData = skinData;
      }
   }

   public static record SkinAndCape(Skin skin, Cape cape) {
   }
}
