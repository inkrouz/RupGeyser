package org.geysermc.geyser;

import java.util.UUID;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;

public interface GeyserLogger extends GeyserCommandSource {
   void severe(String message);

   void severe(String message, Throwable error);

   void error(String message);

   void error(String message, Throwable error);

   void warning(String message);

   void info(String message);

   default void info(Component message) {
      this.sendMessage(message);
   }

   void debug(String message);

   default void debug(@Nullable Object object) {
      if (this.isDebug()) {
         this.info(String.valueOf(object));
      }
   }

   void debug(String message, Object... arguments);

   void setDebug(boolean debug);

   default void debug(GeyserSession session, String message, Object... arguments) {
      if (this.isDebug()) {
         this.debug("(" + session.bedrockUsername() + ") " + message, arguments);
      }
   }

   boolean isDebug();

   @Override
   default String name() {
      return "CONSOLE";
   }

   @Override
   default void sendMessage(@NonNull String message) {
      this.info(message);
   }

   @Override
   default boolean isConsole() {
      return true;
   }

   @Nullable
   @Override
   default UUID playerUuid() {
      return null;
   }

   @Override
   default boolean hasPermission(String permission) {
      return true;
   }
}
