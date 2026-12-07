package org.geysermc.geyser.level.physics;

import java.util.Locale;
import org.checkerframework.checker.nullness.qual.NonNull;

public enum PistonBehavior {
   NORMAL,
   BLOCK,
   DESTROY,
   PUSH_ONLY;

   private static final PistonBehavior[] VALUES = values();

   @NonNull
   public static PistonBehavior getByName(String name) {
      String upperCase = name.toUpperCase(Locale.ROOT);

      for (PistonBehavior type : VALUES) {
         if (type.name().equals(upperCase)) {
            return type;
         }
      }

      return NORMAL;
   }
}
