package org.geysermc.geyser.api.event.bedrock;

import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;

public final class SessionInitializeEvent extends ConnectionEvent {
   public SessionInitializeEvent(GeyserConnection connection) {
      super(connection);
   }
}
