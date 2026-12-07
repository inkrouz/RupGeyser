package org.geysermc.geyser.api.network;

import java.util.Locale;

public enum AuthType {
   OFFLINE,
   ONLINE,
   FLOODGATE;

   private static final AuthType[] VALUES = values();

   public static AuthType getByName(String name) {
      String upperCase = name.toUpperCase(Locale.ROOT);

      for (AuthType type : VALUES) {
         if (type.name().equals(upperCase)) {
            return type;
         }
      }

      return ONLINE;
   }
}
