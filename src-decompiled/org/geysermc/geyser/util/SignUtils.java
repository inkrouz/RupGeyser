package org.geysermc.geyser.util;

public class SignUtils {
   public static final int SIGN_WIDTH_MAX = 90;
   public static final int HANGING_SIGN_WIDTH_MAX = 60;

   public static int getCharacterWidth(char c) {
      return switch (c) {
         case ' ', 'I', '[', ']', 't', '×', 'ï' -> 4;
         case '!', ',', '.', ':', ';', 'i', '|', '¡' -> 2;
         case '"', '(', ')', '*', '<', '>', 'f', 'k', '{', '}' -> 5;
         case '\'', 'l', 'ì', 'í' -> 3;
         case '@', '~', '®' -> 7;
         default -> 6;
      };
   }

   public static int getSignWidthMax(boolean hanging) {
      return hanging ? 60 : 90;
   }
}
