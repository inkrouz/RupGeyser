package org.geysermc.geyser;

import java.nio.file.Files;
import java.nio.file.Path;
import org.geysermc.geyser.configuration.GeyserConfig;
import org.geysermc.geyser.text.GeyserLocale;

public class FloodgateKeyLoader {
   public static Path getKeyPath(GeyserConfig config, Path floodgateDataFolder, Path geyserDataFolder, GeyserLogger logger) {
      if (floodgateDataFolder != null) {
         Path autoKey = floodgateDataFolder.resolve("key.pem");
         if (Files.exists(autoKey)) {
            logger.debug(GeyserLocale.getLocaleStringLog("geyser.bootstrap.floodgate.auto_loaded"));
            return autoKey;
         }

         logger.error(GeyserLocale.getLocaleStringLog("geyser.bootstrap.floodgate.missing_key"));
      }

      Path floodgateKey = geyserDataFolder.resolve(config.advanced().floodgateKeyFile());
      if (!Files.exists(floodgateKey)) {
         logger.error(GeyserLocale.getLocaleStringLog("geyser.bootstrap.floodgate.not_installed"));
      }

      return floodgateKey;
   }
}
