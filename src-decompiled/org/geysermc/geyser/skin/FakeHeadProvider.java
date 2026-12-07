package org.geysermc.geyser.skin;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.skin.Cape;
import org.geysermc.geyser.api.skin.Skin;
import org.geysermc.geyser.api.skin.SkinData;
import org.geysermc.geyser.api.skin.SkinGeometry;
import org.geysermc.geyser.entity.type.LivingEntity;
import org.geysermc.geyser.entity.type.player.AvatarEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.Texture;
import org.geysermc.mcprotocollib.auth.texture.TextureType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;

public class FakeHeadProvider {
   private static final LoadingCache<FakeHeadProvider.FakeHeadEntry, SkinData> MERGED_SKINS_LOADING_CACHE = CacheBuilder.newBuilder()
      .expireAfterAccess(1L, TimeUnit.HOURS)
      .maximumSize(10000L)
      .build(
         new CacheLoader<FakeHeadProvider.FakeHeadEntry, SkinData>() {
            public SkinData load(@NonNull FakeHeadProvider.FakeHeadEntry fakeHeadEntry) throws Exception {
               SkinData skinData = SkinProvider.getOrDefault(SkinProvider.requestSkinData(fakeHeadEntry.getEntity(), fakeHeadEntry.getSession()), null, 5);
               if (skinData == null) {
                  throw new Exception("Couldn't load player's original skin");
               } else {
                  Skin skin = skinData.skin();
                  Cape cape = skinData.cape();
                  SkinGeometry geometry = skinData.geometry().geometryName().equals("{\"geometry\" :{\"default\" :\"geometry.humanoid.customSlim\"}}")
                     ? SkinProvider.WEARING_CUSTOM_SKULL_SLIM
                     : SkinProvider.WEARING_CUSTOM_SKULL;
                  Skin headSkin = SkinProvider.getOrDefault(
                     SkinProvider.requestSkin(fakeHeadEntry.getEntity().uuid(), fakeHeadEntry.getFakeHeadSkinUrl(), false), SkinProvider.EMPTY_SKIN, 5
                  );
                  BufferedImage originalSkinImage = SkinProvider.imageDataToBufferedImage(skin.skinData(), 64, skin.skinData().length / 4 / 64);
                  BufferedImage headSkinImage = SkinProvider.imageDataToBufferedImage(headSkin.skinData(), 64, headSkin.skinData().length / 4 / 64);
                  Graphics2D graphics2D = originalSkinImage.createGraphics();
                  graphics2D.setComposite(AlphaComposite.Clear);
                  graphics2D.fillRect(0, 0, 64, 16);
                  graphics2D.setComposite(AlphaComposite.SrcOver);
                  graphics2D.drawImage(headSkinImage, 0, 0, 64, 16, 0, 0, 64, 16, null);
                  graphics2D.dispose();
                  String skinKey = "customPlayerHead_" + fakeHeadEntry.getFakeHeadSkinUrl() + "_" + skin.textureUrl();
                  byte[] targetSkinData = SkinProvider.bufferedImageToImageData(originalSkinImage);
                  Skin mergedSkin = new Skin(skinKey, targetSkinData);
                  fakeHeadEntry.setEntity(null);
                  fakeHeadEntry.setSession(null);
                  return new SkinData(mergedSkin, cape, geometry);
               }
            }
         }
      );

   public static void setHead(GeyserSession session, AvatarEntity entity, @Nullable ResolvableProfile profile) {
      if (profile != null) {
         ResolvableProfile current = session.getPlayerWithCustomHeads().get(entity.uuid());
         if (!profile.equals(current)) {
            SkinManager.resolveProfile(profile).whenCompleteAsync((resolved, throwable) -> {
               if (throwable != null) {
                  GeyserImpl.getInstance().getLogger().error(GeyserLocale.getLocaleStringLog("geyser.skin.fail", entity.uuid()), throwable);
               } else {
                  loadHeadFromProfile(session, entity, profile, resolved);
               }
            });
         }
      }
   }

   private static void loadHeadFromProfile(GeyserSession session, AvatarEntity entity, ResolvableProfile original, GameProfile resolved) {
      Texture skinTexture = SkinManager.getTextureDataFromProfile(resolved, TextureType.SKIN);
      if (skinTexture != null) {
         session.getPlayerWithCustomHeads().put(entity.uuid(), original);
         SkinProvider.getExecutorService()
            .execute(
               () -> {
                  try {
                     SkinData mergedSkinData = (SkinData)MERGED_SKINS_LOADING_CACHE.get(
                        new FakeHeadProvider.FakeHeadEntry(entity.getSkinId(), skinTexture.getURL(), entity, session)
                     );
                     SkinManager.sendSkinPacket(session, entity, mergedSkinData);
                  } catch (ExecutionException var5) {
                     GeyserImpl.getInstance().getLogger().error("Couldn't merge skin of " + entity.getUsername() + " with head skin " + resolved, var5);
                  }
               }
            );
      }
   }

   public static void restoreOriginalSkin(GeyserSession session, LivingEntity livingEntity) {
      if (livingEntity instanceof AvatarEntity entity) {
         if (session.getPlayerWithCustomHeads().remove(entity.uuid()) != null) {
            SkinProvider.requestSkinData(entity, session).whenCompleteAsync((skinData, throwable) -> {
               if (throwable != null) {
                  GeyserImpl.getInstance().getLogger().error(GeyserLocale.getLocaleStringLog("geyser.skin.fail", entity.uuid()), throwable);
               } else {
                  SkinManager.sendSkinPacket(session, entity, skinData);
               }
            });
         }
      }
   }

   private static class FakeHeadEntry {
      private final String originalSkinId;
      private final String fakeHeadSkinUrl;
      @Nullable
      private AvatarEntity entity;
      @Nullable
      private GeyserSession session;

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            FakeHeadProvider.FakeHeadEntry that = (FakeHeadProvider.FakeHeadEntry)o;
            return Objects.equals(this.originalSkinId, that.originalSkinId) && Objects.equals(this.fakeHeadSkinUrl, that.fakeHeadSkinUrl);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.originalSkinId, this.fakeHeadSkinUrl);
      }

      @Generated
      public FakeHeadEntry(
         final String originalSkinId, final String fakeHeadSkinUrl, @Nullable final AvatarEntity entity, @Nullable final GeyserSession session
      ) {
         this.originalSkinId = originalSkinId;
         this.fakeHeadSkinUrl = fakeHeadSkinUrl;
         this.entity = entity;
         this.session = session;
      }

      @Generated
      public String getOriginalSkinId() {
         return this.originalSkinId;
      }

      @Generated
      public String getFakeHeadSkinUrl() {
         return this.fakeHeadSkinUrl;
      }

      @Generated
      @Nullable
      public AvatarEntity getEntity() {
         return this.entity;
      }

      @Generated
      @Nullable
      public GeyserSession getSession() {
         return this.session;
      }

      @Generated
      public void setEntity(@Nullable final AvatarEntity entity) {
         this.entity = entity;
      }

      @Generated
      public void setSession(@Nullable final GeyserSession session) {
         this.session = session;
      }
   }
}
