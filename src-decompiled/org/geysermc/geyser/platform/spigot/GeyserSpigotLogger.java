package org.geysermc.geyser.platform.spigot;

import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.Generated;
import org.geysermc.geyser.GeyserLogger;

public class GeyserSpigotLogger implements GeyserLogger {
   private final Logger logger;
   private boolean debug;

   @Override
   public void severe(String message) {
      this.logger.severe(message);
   }

   @Override
   public void severe(String message, Throwable error) {
      this.logger.log(Level.SEVERE, message, error);
   }

   @Override
   public void error(String message) {
      this.logger.warning(message);
   }

   @Override
   public void error(String message, Throwable error) {
      this.logger.log(Level.WARNING, message, error);
   }

   @Override
   public void warning(String message) {
      this.error(message);
   }

   @Override
   public void info(String message) {
      this.logger.info(message);
   }

   @Override
   public void debug(String message) {
      if (this.debug) {
         this.info(message);
      }
   }

   @Override
   public void debug(String message, Object... arguments) {
      if (this.debug) {
         this.info(String.format(message, arguments));
      }
   }

   @Generated
   public GeyserSpigotLogger(final Logger logger) {
      this.logger = logger;
   }

   @Generated
   @Override
   public boolean isDebug() {
      return this.debug;
   }

   @Generated
   @Override
   public void setDebug(final boolean debug) {
      this.debug = debug;
   }
}
