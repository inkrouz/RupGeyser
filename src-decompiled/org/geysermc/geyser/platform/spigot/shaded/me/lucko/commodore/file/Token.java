package org.geysermc.geyser.platform.spigot.shaded.me.lucko.commodore.file;

public interface Token {
   public static enum ConstantToken implements Token {
      OPEN_BRACKET,
      CLOSE_BRACKET,
      SEMICOLON,
      EOF;
   }

   public static final class StringToken implements Token {
      private final String string;

      StringToken(String string) {
         this.string = string;
      }

      public String getString() {
         return this.string;
      }
   }
}
