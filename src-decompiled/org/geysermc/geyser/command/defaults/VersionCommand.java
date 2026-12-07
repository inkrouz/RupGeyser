package org.geysermc.geyser.command.defaults;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.List;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.MinecraftVersion;
import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.util.WebUtils;

public class VersionCommand extends GeyserCommand {
   private static final String SUPPORTED_BEDROCK_RANGE;
   private static final String SUPPORTED_JAVA_RANGE;
   private final GeyserImpl geyser;

   public VersionCommand(GeyserImpl geyser, String name, String description, String permission) {
      super(name, description, permission, TriState.NOT_SET);
      this.geyser = geyser;
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      GeyserCommandSource source = context.sender();
      source.sendMessage(
         GeyserLocale.getPlayerLocaleString(
            "geyser.commands.version.version", source.locale(), "Geyser", "2.11.3-SNAPSHOT (git-master-916f0fb)", SUPPORTED_JAVA_RANGE, SUPPORTED_BEDROCK_RANGE
         )
      );
      if (GeyserImpl.getInstance().isProductionEnvironment() && (source.isConsole() || this.geyser.platformType() != PlatformType.STANDALONE)) {
         if (GeyserImpl.IS_DEV) {
            source.sendMessage("Вы используете тестовую сборку Geyser-Spigot сервера LiteWay. Телеграмм разработчика — xDark1sNet");
         } else {
            source.sendMessage(GeyserLocale.getPlayerLocaleString("geyser.commands.version.checking", source.locale()));

            try {
               int buildNumber = this.geyser.buildNumber();
               JsonObject response = WebUtils.getJson("https://download.geysermc.org/v2/projects/geyser/versions/latest/builds/latest");
               int latestBuildNumber = response.get("build").getAsInt();
               if (latestBuildNumber == buildNumber) {
                  source.sendMessage(GeyserLocale.getPlayerLocaleString("geyser.commands.version.no_updates", source.locale()));
                  return;
               }

               source.sendMessage(
                  GeyserLocale.getPlayerLocaleString(
                     "geyser.commands.version.outdated", source.locale(), latestBuildNumber - buildNumber, "https://geysermc.org/download"
                  )
               );
            } catch (IOException var6) {
               GeyserImpl.getInstance().getLogger().error(GeyserLocale.getLocaleStringLog("geyser.commands.version.failed"), var6);
               source.sendMessage("§c" + GeyserLocale.getPlayerLocaleString("geyser.commands.version.failed", source.locale()));
            }
         }
      }
   }

   static {
      List<MinecraftVersion> bedrockVersions = GameProtocol.SUPPORTED_BEDROCK_VERSIONS;
      if (bedrockVersions.size() > 1) {
         SUPPORTED_BEDROCK_RANGE = bedrockVersions.getFirst().versionString() + " - " + bedrockVersions.getLast().versionString();
      } else {
         SUPPORTED_BEDROCK_RANGE = bedrockVersions.getFirst().versionString();
      }

      List<String> javaVersions = GameProtocol.getJavaVersions();
      if (javaVersions.size() > 1) {
         SUPPORTED_JAVA_RANGE = javaVersions.getFirst() + " - " + javaVersions.getLast();
      } else {
         SUPPORTED_JAVA_RANGE = javaVersions.getFirst();
      }
   }
}
