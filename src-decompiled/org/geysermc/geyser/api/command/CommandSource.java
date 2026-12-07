package org.geysermc.geyser.api.command;

import java.util.UUID;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.jspecify.annotations.Nullable;

public interface CommandSource {
   String name();

   void sendMessage(String message);

   default void sendMessage(String[] messages) {
      for (String message : messages) {
         this.sendMessage(message);
      }
   }

   boolean isConsole();

   @Nullable
   UUID playerUuid();

   @Nullable
   GeyserConnection connection();

   String locale();

   boolean hasPermission(String permission);
}
