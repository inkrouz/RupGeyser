package org.geysermc.geyser.util;

import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.inventory.item.DyeColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.HSVLike;

public final class ColorUtils {
   private ColorUtils() {
   }

   public static HSVLike toHSV(int rgbValue) {
      int r = (rgbValue & 0xFF0000) >> 16;
      int g = (rgbValue & 0xFF00) >> 8;
      int b = rgbValue & 0xFF;
      return HSVLike.fromRGB(r, g, b);
   }

   public static float distance(final HSVLike self, final HSVLike other) {
      float hueDistance = 3.0F * Math.min(Math.abs(self.h() - other.h()), 1.0F - Math.abs(self.h() - other.h()));
      float saturationDiff = self.s() - other.s();
      float valueDiff = self.v() - other.v();
      return hueDistance * hueDistance + saturationDiff * saturationDiff + valueDiff * valueDiff;
   }

   public static int argbAlpha(int color) {
      return color >>> 24;
   }

   public static int argbRed(int color) {
      return color >> 16 & 0xFF;
   }

   public static int argbGreen(int color) {
      return color >> 8 & 0xFF;
   }

   public static int argbBlue(int color) {
      return color & 0xFF;
   }

   public static int argbColor(final int alpha, final int red, final int green, final int blue) {
      return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
   }

   public static int argbOpaque(final int color) {
      return color | 0xFF000000;
   }

   public static int mixDyes(@Nullable Integer current, List<DyeColor> dyes) {
      int totalRed = 0;
      int totalGreen = 0;
      int totalBlue = 0;
      int totalIntensity = 0;
      int colorCount = 0;
      if (current != null) {
         int red = argbRed(current);
         int green = argbGreen(current);
         int blue = argbBlue(current);
         totalIntensity += Math.max(red, Math.max(green, blue));
         totalRed += red;
         totalGreen += green;
         totalBlue += blue;
         colorCount++;
      }

      for (DyeColor dye : dyes) {
         int color = dye.getTextureDiffuseColor();
         int red = argbRed(color);
         int green = argbGreen(color);
         int blue = argbBlue(color);
         totalIntensity += Math.max(red, Math.max(green, blue));
         totalRed += red;
         totalGreen += green;
         totalBlue += blue;
         colorCount++;
      }

      int red = totalRed / colorCount;
      int green = totalGreen / colorCount;
      int blue = totalBlue / colorCount;
      float averageIntensity = (float)totalIntensity / (float)colorCount;
      float resultIntensity = (float)Math.max(red, Math.max(green, blue));
      red = (int)((float)red * averageIntensity / resultIntensity);
      green = (int)((float)green * averageIntensity / resultIntensity);
      blue = (int)((float)blue * averageIntensity / resultIntensity);
      return argbColor(0, red, green, blue);
   }
}
