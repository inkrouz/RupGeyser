package org.geysermc.geyser.api.event.bedrock;

import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;

public class SessionDisconnectEvent extends ConnectionEvent {
   private String disconnectReason;

   public SessionDisconnectEvent(GeyserConnection connection, String reason) {
      super(connection);
      this.disconnectReason = reason;
   }

   public String disconnectReason() {
      return this.disconnectReason;
   }

   public void disconnectReason(String disconnectReason) {
      this.disconnectReason = disconnectReason;
   }
}
