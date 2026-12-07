package org.geysermc.geyser.api.util;

import org.jspecify.annotations.Nullable;

public enum TriState {
   NOT_SET,
   TRUE,
   FALSE;

   @Nullable
   public Boolean toBoolean() {
      return switch (this) {
         case TRUE -> true;
         case FALSE -> false;
         default -> null;
      };
   }

   public static TriState fromBoolean(@Nullable Boolean value) {
      return value == null ? NOT_SET : fromBoolean(value.booleanValue());
   }

   public static TriState fromBoolean(boolean value) {
      return value ? TRUE : FALSE;
   }
}
