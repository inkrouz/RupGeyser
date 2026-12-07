package org.geysermc.geyser.util;

import com.google.gson.JsonObject;
import java.net.UnknownHostException;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TextReplacementConfig;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.ClickEvent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextDecoration;
import org.geysermc.geyser.text.GeyserLocale;

public final class VersionCheckUtils {
   @NonNull
   private static OptionalInt LATEST_BEDROCK_RELEASE = OptionalInt.empty();
   private static final int SUPPORTED_JAVA_VERSION = 21;

   public static void checkForOutdatedFloodgate(GeyserLogger logger) {
      try {
         Class.forName("org.geysermc.floodgate.util.TimeSyncerHolder");
         logger.warning(GeyserLocale.getLocaleStringLog("geyser.bootstrap.floodgate.outdated", "https://geysermc.org/download#floodgate"));
      } catch (ClassNotFoundException var2) {
      }
   }

   public static void checkForOutdatedJava(GeyserLogger logger) {
      String javaVersion = System.getProperty("java.version");
      Matcher matcher = Pattern.compile("(?:1\\.)?(\\d+)").matcher(javaVersion);
      if (!matcher.find()) {
         logger.debug("Could not parse Java version string " + javaVersion);
      } else {
         String version = matcher.group(1);

         int majorVersion;
         try {
            majorVersion = Integer.parseInt(version);
         } catch (NumberFormatException var6) {
            logger.debug("Could not format as an int: " + version);
            return;
         }

         if (majorVersion < 21) {
            logger.warning("*********************************************");
            logger.warning("");
            logger.warning(GeyserLocale.getLocaleStringLog("geyser.bootstrap.unsupported_java.header"));
            logger.warning(GeyserLocale.getLocaleStringLog("geyser.bootstrap.unsupported_java.message", 21, javaVersion));
            logger.warning("");
            logger.warning("*********************************************");
         }
      }
   }

   public static void checkForGeyserUpdate(Supplier<GeyserCommandSource> recipient) {
      CompletableFuture.runAsync(
         () -> {
            try {
               JsonObject json = WebUtils.getJson("https://api.geysermc.org/v2/versions/geyser");
               JsonObject bedrock = json.getAsJsonObject("bedrock").getAsJsonObject("protocol");
               int protocolVersion = bedrock.get("id").getAsInt();
               if (GameProtocol.getBedrockCodec(protocolVersion) != null) {
                  LATEST_BEDROCK_RELEASE = OptionalInt.empty();
                  return;
               }

               LATEST_BEDROCK_RELEASE = OptionalInt.of(protocolVersion);
               String newBedrockVersion = bedrock.get("name").getAsString();
               GeyserCommandSource sender = recipient.get();
               Component message = Component.text()
                  .color(NamedTextColor.GREEN)
                  .append(
                     Component.text(GeyserLocale.getPlayerLocaleString("geyser.version.new", sender.locale(), newBedrockVersion))
                        .replaceText(
                           TextReplacementConfig.builder()
                              .match("\\{1\\}")
                              .replacement(
                                 Component.text()
                                    .content("https://geysermc.org/download")
                                    .color(NamedTextColor.BLUE)
                                    .decoration(TextDecoration.UNDERLINED, TextDecoration.State.TRUE)
                                    .clickEvent(ClickEvent.openUrl("https://geysermc.org/download"))
                              )
                              .build()
                        )
                  )
                  .build();
               sender.sendMessage(message);
            } catch (UnknownHostException var7) {
               GeyserImpl.getInstance().getLogger().error("Unable to resolve Geyser api! Cannot check for Geyser updates.");
            } catch (Exception var8) {
               GeyserImpl.getInstance().getLogger().error("Error whilst checking for Geyser update!", var8);
            }
         }
      );
   }

   @NonNull
   public static OptionalInt getLatestBedrockRelease() {
      return LATEST_BEDROCK_RELEASE;
   }

   private VersionCheckUtils() {
   }
}
