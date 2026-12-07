package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.util;

public class EnumUtils {
   public static <T extends Enum<T>> T findEnumInsensitiveCase(Class<T> enumType, String name) {
      for (T constant : (Enum[])enumType.getEnumConstants()) {
         if (constant.name().compareToIgnoreCase(name) == 0) {
            return constant;
         }
      }

      throw new IllegalArgumentException("No enum constant " + enumType.getCanonicalName() + "." + name);
   }
}
