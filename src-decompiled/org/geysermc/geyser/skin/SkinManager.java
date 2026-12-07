package org.geysermc.geyser.skin;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.skin.ImageData;
import org.cloudburstmc.protocol.bedrock.data.skin.SerializedSkin;
import org.cloudburstmc.protocol.bedrock.packet.PlayerSkinPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Entry;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.skin.Cape;
import org.geysermc.geyser.api.skin.Skin;
import org.geysermc.geyser.api.skin.SkinData;
import org.geysermc.geyser.api.skin.SkinGeometry;
import org.geysermc.geyser.entity.type.player.AvatarEntity;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.auth.BedrockClientData;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.util.FileUtils;
import org.geysermc.geyser.util.PlayerListUtils;
import org.geysermc.geyser.util.WebUtils;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.GameProfile.Property;
import org.geysermc.mcprotocollib.auth.texture.Texture;
import org.geysermc.mcprotocollib.auth.texture.TextureModel;
import org.geysermc.mcprotocollib.auth.texture.TextureType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;

public class SkinManager {
   private static final Map<ResolvableProfile, CompletableFuture<GameProfile>> requestedProfiles = new ConcurrentHashMap<>();
   private static final Cache<ResolvableProfile, GameProfile> RESOLVED_PROFILES_CACHE = CacheBuilder.newBuilder().expireAfterAccess(1L, TimeUnit.HOURS).build();
   private static final UUID EMPTY_UUID = new UUID(0L, 0L);
   static final String GEOMETRY = new String(FileUtils.readAllBytes("bedrock/geometries/geo.json"), StandardCharsets.UTF_8);

   public static Entry buildEntryFromCachedSkin(GeyserSession session, AvatarEntity playerEntity) {
      SkinManager.GameProfileData data = SkinManager.GameProfileData.from(playerEntity);
      Skin skin = null;
      Cape cape = null;
      SkinGeometry geometry = SkinGeometry.WIDE;
      if (data != null) {
         skin = SkinProvider.getCachedSkin(data.skinUrl());
         cape = SkinProvider.getCachedCape(data.capeUrl());
         geometry = data.isSlim() ? SkinGeometry.SLIM : SkinGeometry.WIDE;
      }

      if (skin == null || cape == null) {
         SkinData fallbackSkinData = SkinProvider.determineFallbackSkinData(playerEntity.uuid());
         if (skin == null) {
            skin = fallbackSkinData.skin();
            geometry = fallbackSkinData.geometry();
         }

         if (cape == null) {
            cape = fallbackSkinData.cape();
         }
      }

      return PlayerListUtils.buildEntryManually(
         session, playerEntity.uuid(), playerEntity.getUsername(), playerEntity.geyserId(), getSkin(session, skin.textureUrl(), skin, cape, geometry)
      );
   }

   public static void sendSkinPacket(GeyserSession session, AvatarEntity entity, SkinData skinData) {
      Skin skin = skinData.skin();
      Cape cape = skinData.cape();
      SkinGeometry geometry = skinData.geometry();
      if (!entity.uuid().equals(session.getPlayerEntity().uuid()) && (!GameProtocol.is1_21_130orHigher(session.protocolVersion()) || entity.isListed())) {
         PlayerSkinPacket packet = new PlayerSkinPacket();
         packet.setUuid(entity.uuid());
         packet.setOldSkinName("");
         packet.setNewSkinName(skin.textureUrl());
         packet.setSkin(getSkin(session, skin.textureUrl(), skin, cape, geometry));
         packet.setTrustedSkin(true);
         session.sendUpstreamPacket(packet);
      } else {
         Entry entry = PlayerListUtils.buildEntryManually(
            session, entity.uuid(), entity.getUsername(), entity.geyserId(), getSkin(session, skin.textureUrl(), skin, cape, geometry)
         );
         session.scheduleInEventLoop(() -> PlayerListUtils.sendSkinUsingPlayerList(session, entry, entity, entity.isListed()), 100L, TimeUnit.MILLISECONDS);
      }
   }

   private static SerializedSkin getSkin(GeyserSession session, String skinId, Skin skin, Cape cape, SkinGeometry geometry) {
      return SerializedSkin.builder()
         .skinId(skinId)
         .skinResourcePatch(geometry.geometryName())
         .skinData(ImageData.of(skin.skinData()))
         .capeData(ImageData.of(cape.capeData()))
         .geometryData(geometry.geometryData().isBlank() ? GEOMETRY : geometry.geometryData())
         .premium(true)
         .capeId(cape.capeId())
         .fullSkinId(skinId)
         .geometryDataEngineVersion(session.getClientData().getGameVersion())
         .overridingPlayerAppearance(true)
         .color(new Color(0, true))
         .trusted(true)
         .profileHash("")
         .build();
   }

   public static CompletableFuture<GameProfile> resolveProfile(ResolvableProfile profile) {
      GameProfile partial = profile.getProfile();
      if (!profile.isDynamic()) {
         return CompletableFuture.completedFuture(partial);
      } else if (!partial.getProperties().isEmpty() || partial.getId() == null && partial.getName() == null) {
         String name = partial.getName() == null ? "" : partial.getName();
         UUID uuid = partial.getName() == null ? EMPTY_UUID : createOfflinePlayerUUID(partial.getName());
         GameProfile completed = new GameProfile(uuid, name);
         completed.setProperties(partial.getProperties());
         return CompletableFuture.completedFuture(completed);
      } else {
         GameProfile cached = (GameProfile)RESOLVED_PROFILES_CACHE.getIfPresent(profile);
         return cached != null
            ? CompletableFuture.completedFuture(cached)
            : requestedProfiles.computeIfAbsent(
               profile,
               resolvableProfile -> {
                  CompletableFuture<GameProfile> future = (partial.getName() != null
                        ? SkinProvider.requestUUIDFromUsername(partial.getName()).thenApply(uuidx -> new GameProfile(uuidx, partial.getName()))
                        : SkinProvider.requestUsernameFromUUID(partial.getId()).thenApply(name -> new GameProfile(partial.getId(), name)))
                     .<GameProfile>thenCompose(
                        nameAndUUID -> nameAndUUID.getId() != null && nameAndUUID.getName() != null
                              ? SkinProvider.requestTexturesFromUUID(nameAndUUID.getId()).thenApply(encoded -> {
                                 if (encoded == null) {
                                    return partial;
                                 } else {
                                    nameAndUUID.setProperties(List.of(new Property("textures", encoded)));
                                    return (GameProfile)nameAndUUID;
                                 }
                              })
                              : CompletableFuture.completedFuture(partial)
                     )
                     .thenApply(resolved -> {
                        RESOLVED_PROFILES_CACHE.put(resolvableProfile, resolved);
                        return (GameProfile)resolved;
                     });
                  return future.whenComplete((r, t) -> requestedProfiles.remove(resolvableProfile));
               }
            );
      }
   }

   @Nullable
   public static Texture getTextureDataFromProfile(GameProfile profile, TextureType type) {
      Map<TextureType, Texture> textures;
      try {
         textures = profile.getTextures(false);
      } catch (IllegalStateException var4) {
         GeyserImpl.getInstance().getLogger().debug("Could not decode textures from game profile (%s)! Got: %s", profile, var4);
         return null;
      }

      return textures == null ? null : textures.get(type);
   }

   public static void requestAndHandleSkinAndCape(AvatarEntity entity, GeyserSession session, Consumer<SkinProvider.SkinAndCape> skinAndCapeConsumer) {
      SkinProvider.requestSkinData(entity, session).whenCompleteAsync((skinData, throwable) -> {
         if (skinData != null && skinData.geometry() != null) {
            sendSkinPacket(session, entity, skinData);
         }

         if (skinAndCapeConsumer != null) {
            skinAndCapeConsumer.accept(skinData == null ? null : new SkinProvider.SkinAndCape(skinData.skin(), skinData.cape()));
         }
      });
   }

   public static void handleBedrockSkin(AvatarEntity playerEntity, BedrockClientData clientData) {
      GeyserImpl geyser = GeyserImpl.getInstance();
      if (geyser.config().debugMode()) {
         geyser.getLogger().info(GeyserLocale.getLocaleStringLog("geyser.skin.bedrock.register", playerEntity.getUsername(), playerEntity.uuid()));
      }

      try {
         byte[] skinBytes = clientData.getSkinData();
         byte[] capeBytes = clientData.getCapeData();
         byte[] geometryNameBytes = clientData.getGeometryName();
         byte[] geometryBytes = clientData.getGeometryData();
         if (skinBytes.length <= 65536 && !clientData.isPersonaSkin()) {
            SkinProvider.storeBedrockSkin(playerEntity.uuid(), clientData.getSkinId(), skinBytes);
            SkinProvider.storeBedrockGeometry(playerEntity.uuid(), geometryNameBytes, geometryBytes);
         } else if (geyser.config().debugMode()) {
            geyser.getLogger().info(GeyserLocale.getLocaleStringLog("geyser.skin.bedrock.fail", playerEntity.getUsername()));
            geyser.getLogger()
               .debug("The size of '" + playerEntity.getUsername() + "' skin is: " + clientData.getSkinImageWidth() + "x" + clientData.getSkinImageHeight());
         }

         if (!clientData.getCapeId().isEmpty()) {
            SkinProvider.storeBedrockCape(clientData.getCapeId(), capeBytes);
         }
      } catch (Exception var7) {
         throw new AssertionError("Failed to cache skin for bedrock user (" + playerEntity.getUsername() + "): ", var7);
      }
   }

   public static UUID createOfflinePlayerUUID(String username) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
   }

   public static record GameProfileData(String skinUrl, String capeUrl, boolean isSlim) {
      private static final String DEFAULT_FLOODGATE_STEVE = "https://textures.minecraft.net/texture/31f477eb1a7beee631c2ca64d06f8f68fa93a3386d04452ab27f43acdf1b60cb";

      @Nullable
      public static SkinManager.GameProfileData from(AvatarEntity entity) {
         Map<TextureType, Texture> textures = entity.getTextures();
         if (textures == null) {
            return null;
         } else {
            Texture skin = textures.get(TextureType.SKIN);
            if (skin == null) {
               return null;
            } else {
               String skinUrl = WebUtils.toHttps(skin.getURL());
               if (Objects.equals("https://textures.minecraft.net/texture/31f477eb1a7beee631c2ca64d06f8f68fa93a3386d04452ab27f43acdf1b60cb", skinUrl)) {
                  return null;
               } else {
                  Texture cape = textures.get(TextureType.CAPE);
                  String capeUrl = cape == null ? null : WebUtils.toHttps(cape.getURL());
                  return new SkinManager.GameProfileData(skinUrl, capeUrl, skin.getModel() == TextureModel.SLIM);
               }
            }
         }
      }
   }
}
