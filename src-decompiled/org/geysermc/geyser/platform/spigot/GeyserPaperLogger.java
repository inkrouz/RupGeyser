package org.geysermc.geyser.platform.spigot;

import java.util.logging.Logger;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.plugin.Plugin;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;

public final class GeyserPaperLogger extends GeyserSpigotLogger {
   private final ComponentLogger componentLogger;

   public GeyserPaperLogger(Plugin plugin, Logger logger) {
      super(logger);
      this.componentLogger = plugin.getComponentLogger();
   }

   @Override
   public void sendMessage(Component message) {
      this.componentLogger.info("{}", PaperAdventure.toNativeComponent(message));
   }

   static boolean supported() {
      try {
         Plugin.class.getMethod("getComponentLogger");
         return true;
      } catch (NoSuchMethodException var1) {
         return false;
      }
   }
}
