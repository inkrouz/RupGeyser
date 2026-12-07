package org.geysermc.geyser.text;

import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.TeamColor;

public class ChatColor {
   public static final String ANSI_RESET = "\u001b[0m";
   public static final char ESCAPE = '§';
   public static final String BLACK = "§0";
   public static final String DARK_BLUE = "§1";
   public static final String DARK_GREEN = "§2";
   public static final String DARK_AQUA = "§3";
   public static final String DARK_RED = "§4";
   public static final String DARK_PURPLE = "§5";
   public static final String GOLD = "§6";
   public static final String GRAY = "§7";
   public static final String DARK_GRAY = "§8";
   public static final String BLUE = "§9";
   public static final String GREEN = "§a";
   public static final String AQUA = "§b";
   public static final String RED = "§c";
   public static final String LIGHT_PURPLE = "§d";
   public static final String YELLOW = "§e";
   public static final String WHITE = "§f";
   public static final String OBFUSCATED = "§k";
   public static final String BOLD = "§l";
   public static final String STRIKETHROUGH = "§m";
   public static final String UNDERLINE = "§n";
   public static final String ITALIC = "§o";
   public static final String RESET = "§r";

   public static String toANSI(String string) {
      string = string.replace("§l", "\u001b[1m");
      string = string.replace("§k", "\u001b[5m");
      string = string.replace("§o", "\u001b[3m");
      string = string.replace("§n", "\u001b[4m");
      string = string.replace("§m", "\u001b[9m");
      string = string.replace("§r", "\u001b[0m");
      string = string.replace("§0", "\u001b[0;30m");
      string = string.replace("§1", "\u001b[0;34m");
      string = string.replace("§2", "\u001b[0;32m");
      string = string.replace("§3", "\u001b[0;36m");
      string = string.replace("§4", "\u001b[0;31m");
      string = string.replace("§5", "\u001b[0;35m");
      string = string.replace("§6", "\u001b[0;33m");
      string = string.replace("§7", "\u001b[0;37m");
      string = string.replace("§8", "\u001b[30;1m");
      string = string.replace("§9", "\u001b[34;1m");
      string = string.replace("§a", "\u001b[32;1m");
      string = string.replace("§b", "\u001b[36;1m");
      string = string.replace("§c", "\u001b[31;1m");
      string = string.replace("§d", "\u001b[35;1m");
      string = string.replace("§e", "\u001b[33;1m");
      return string.replace("§f", "\u001b[37;1m");
   }

   public static String colorDisplayOrder(int index) {
      return switch (index) {
         case 0 -> "§0";
         case 1 -> "§1";
         case 2 -> "§2";
         case 3 -> "§3";
         case 4 -> "§4";
         case 5 -> "§5";
         case 6 -> "§6";
         case 7 -> "§7";
         case 8 -> "§8";
         case 9 -> "§9";
         case 10 -> "§a";
         case 11 -> "§b";
         case 12 -> "§c";
         case 13 -> "§d";
         case 14 -> "§e";
         case 15 -> "§f";
         case 16 -> "§k";
         case 17 -> "§l";
         default -> "§o";
      };
   }

   public static String chatColorFor(TeamColor teamColor) {
      return switch (teamColor) {
         case BLACK -> "§0";
         case DARK_BLUE -> "§1";
         case DARK_GREEN -> "§2";
         case DARK_AQUA -> "§3";
         case DARK_RED -> "§4";
         case DARK_PURPLE -> "§5";
         case GOLD -> "§6";
         case GRAY -> "§7";
         case DARK_GRAY -> "§8";
         case BLUE -> "§9";
         case GREEN -> "§a";
         case AQUA -> "§b";
         case RED -> "§c";
         case LIGHT_PURPLE -> "§d";
         case YELLOW -> "§e";
         case WHITE -> "§f";
      };
   }
}
