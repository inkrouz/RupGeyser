package org.geysermc.geyser.platform.spigot;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.geysermc.geyser.util.metrics.MetricsPlatform;

public final class SpigotMetrics implements MetricsPlatform {
   private final YamlConfiguration config;

   public SpigotMetrics(Plugin plugin) {
      File bStatsFolder = new File(plugin.getDataFolder().getParentFile(), "bStats");
      File configFile = new File(bStatsFolder, "config.yml");
      this.config = YamlConfiguration.loadConfiguration(configFile);
      if (!this.config.isSet("serverUuid")) {
         this.config.addDefault("enabled", true);
         this.config.addDefault("serverUuid", UUID.randomUUID().toString());
         this.config.addDefault("logFailedRequests", false);
         this.config.addDefault("logSentData", false);
         this.config.addDefault("logResponseStatusText", false);
         this.config
            .options()
            .header(
               "bStats (https://bStats.org) collects some basic information for plugin authors, like how\nmany people use their plugin and their total player count. It's recommended to keep bStats\nenabled, but if you're not comfortable with this, you can turn this setting off. There is no\nperformance penalty associated with having metrics enabled, and data sent to bStats is fully\nanonymous."
            )
            .copyDefaults(true);

         try {
            this.config.save(configFile);
         } catch (IOException var5) {
         }
      }
   }

   @Override
   public boolean enabled() {
      return this.config.getBoolean("enabled", true);
   }

   @Override
   public String serverUuid() {
      return this.config.getString("serverUuid");
   }

   @Override
   public boolean logFailedRequests() {
      return this.config.getBoolean("logFailedRequests", false);
   }

   @Override
   public boolean logSentData() {
      return this.config.getBoolean("logSentData", false);
   }

   @Override
   public boolean logResponseStatusText() {
      return this.config.getBoolean("logResponseStatusText", false);
   }
}
