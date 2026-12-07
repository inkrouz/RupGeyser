package org.geysermc.geyser.item.hashing.data;

import java.util.Locale;

public enum FireworkExplosionShape {
   SMALL_BALL,
   LARGE_BALL,
   STAR,
   CREEPER,
   BURST;

   public static FireworkExplosionShape fromJavaIdentifier(String identifier) {
      for (FireworkExplosionShape shape : values()) {
         if (shape.name().toLowerCase(Locale.ROOT).equals(identifier)) {
            return shape;
         }
      }

      return null;
   }
}
