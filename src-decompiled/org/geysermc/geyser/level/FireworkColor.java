package org.geysermc.geyser.level;

import java.util.Locale;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.HSVLike;
import org.geysermc.geyser.util.ColorUtils;

public enum FireworkColor {
   BLACK(1973019),
   RED(11743532),
   GREEN(3887386),
   BROWN(5320730),
   BLUE(2437522),
   PURPLE(8073150),
   CYAN(2651799),
   LIGHT_GRAY(11250603, "silver"),
   GRAY(4408131),
   PINK(14188952),
   LIME(4312372),
   YELLOW(14602026),
   LIGHT_BLUE(6719955, "lightBlue"),
   MAGENTA(12801229),
   ORANGE(15435844),
   WHITE(15790320);

   private static final FireworkColor[] VALUES = values();
   private final TextColor color;
   private final String name;

   private FireworkColor(int rgbValue, String name) {
      this.color = TextColor.color(rgbValue);
      this.name = name;
   }

   private FireworkColor(int rgbValue) {
      this.color = TextColor.color(rgbValue);
      this.name = this.name().toLowerCase(Locale.ROOT);
   }

   public static byte fromJavaRGB(int rgbValue) {
      HSVLike hsv = ColorUtils.toHSV(rgbValue);
      return (byte)nearestTo(hsv).ordinal();
   }

   @NonNull
   private static FireworkColor nearestTo(final HSVLike any) {
      float matchedDistance = Float.MAX_VALUE;
      FireworkColor match = VALUES[0];

      for (FireworkColor potential : VALUES) {
         float distance = ColorUtils.distance(any, potential.color.asHSV());
         if (distance < matchedDistance) {
            match = potential;
            matchedDistance = distance;
         }

         if (distance == 0.0F) {
            break;
         }
      }

      return match;
   }

   public static int fromBedrockId(int id) {
      for (FireworkColor fireworkColor : VALUES) {
         if (fireworkColor.ordinal() == id) {
            return fireworkColor.color.value();
         }
      }

      return WHITE.color.value();
   }

   @Generated
   public String getName() {
      return this.name;
   }
}
