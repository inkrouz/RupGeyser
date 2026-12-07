package org.geysermc.geyser.api.event.connection;

import org.geysermc.event.Event;
import org.geysermc.geyser.api.connection.GeyserConnection;

public abstract class ConnectionEvent implements Event {
   private final GeyserConnection connection;

   public ConnectionEvent(GeyserConnection connection) {
      this.connection = connection;
   }

   public GeyserConnection connection() {
      return this.connection;
   }
}
