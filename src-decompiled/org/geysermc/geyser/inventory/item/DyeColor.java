package org.geysermc.geyser.inventory.item;

import java.util.Locale;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.util.ColorUtils;

public enum DyeColor {
   WHITE(16383998),
   ORANGE(16351261),
   MAGENTA(13061821),
   LIGHT_BLUE(3847130),
   YELLOW(16701501),
   LIME(8439583),
   PINK(15961002),
   GRAY(4673362),
   LIGHT_GRAY(10329495),
   CYAN(1481884),
   PURPLE(8991416),
   BLUE(3949738),
   BROWN(8606770),
   GREEN(6192150),
   RED(11546150),
   BLACK(1908001);

   private static final DyeColor[] VALUES = values();
   private final String javaIdentifier = this.name().toLowerCase(Locale.ROOT);
   private final int textureDiffuseColor;

   private DyeColor(int textureDiffuseColor) {
      this.textureDiffuseColor = ColorUtils.argbOpaque(textureDiffuseColor);
   }

   @Nullable
   public static DyeColor getById(int id) {
      return id >= 0 && id < VALUES.length ? VALUES[id] : null;
   }

   public static DyeColor getOrDefault(@Nullable Integer id, DyeColor defaultValue) {
      if (id == null) {
         return defaultValue;
      } else {
         DyeColor color = getById(id);
         return color == null ? defaultValue : color;
      }
   }

   @Nullable
   public static DyeColor getByJavaIdentifier(String javaIdentifier) {
      for (DyeColor dyeColor : VALUES) {
         if (dyeColor.javaIdentifier.equals(javaIdentifier)) {
            return dyeColor;
         }
      }

      return null;
   }

   @Generated
   public String getJavaIdentifier() {
      return this.javaIdentifier;
   }

   @Generated
   public int getTextureDiffuseColor() {
      return this.textureDiffuseColor;
   }
}
