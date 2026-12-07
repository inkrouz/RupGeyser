package org.geysermc.geyser.skin;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.skin.Skin;
import org.geysermc.geyser.util.AssetUtils;

public final class ProvidedSkins {
   private static final ProvidedSkins.ProvidedSkin[] PROVIDED_SKINS = new ProvidedSkins.ProvidedSkin[]{
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/alex.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/ari.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/efe.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/kai.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/makena.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/noor.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/steve.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/sunny.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/slim/zuri.png", true),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/alex.png", false),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/ari.png", false),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/efe.png", false),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/kai.png", false),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/makena.png", false),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/noor.png", false),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/steve.png", false),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/sunny.png", false),
      new ProvidedSkins.ProvidedSkin("textures/entity/player/wide/zuri.png", false)
   };

   public static ProvidedSkins.ProvidedSkin getDefaultPlayerSkin(UUID uuid) {
      return PROVIDED_SKINS[Math.floorMod(uuid.hashCode(), PROVIDED_SKINS.length)];
   }

   private ProvidedSkins() {
   }

   public static void init() {
   }

   static {
      Path folder = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("cache").resolve("default_player_skins");
      folder.toFile().mkdirs();
      folder.resolve("slim").toFile().mkdir();
      folder.resolve("wide").toFile().mkdir();
   }

   public static final class ProvidedSkin {
      private Skin data;
      private final boolean slim;

      ProvidedSkin(String asset, boolean slim) {
         this.slim = slim;
         Path folder = GeyserImpl.getInstance()
            .getBootstrap()
            .getConfigFolder()
            .resolve("cache")
            .resolve("default_player_skins")
            .resolve(slim ? "slim" : "wide");
         String assetName = asset.substring(asset.lastIndexOf(47) + 1);
         Path location = folder.resolve(assetName);
         AssetUtils.addTask(
            !Files.exists(location), new AssetUtils.ClientJarTask("assets/minecraft/" + asset, stream -> AssetUtils.saveFile(location, stream), () -> {
               try {
                  BufferedImage image;
                  try (InputStream stream = Files.newInputStream(location)) {
                     image = ImageIO.read(stream);
                  }

                  byte[] byteData = SkinProvider.bufferedImageToImageData(image);
                  image.flush();
                  String identifier = "geysermc:" + assetName + "_" + (slim ? "slim" : "wide");
                  this.data = new Skin(identifier, byteData, true);
               } catch (IOException var10) {
                  var10.printStackTrace();
               }
            })
         );
      }

      public Skin getData() {
         return Objects.requireNonNullElse(this.data, SkinProvider.EMPTY_SKIN);
      }

      public boolean isSlim() {
         return this.slim;
      }
   }
}
