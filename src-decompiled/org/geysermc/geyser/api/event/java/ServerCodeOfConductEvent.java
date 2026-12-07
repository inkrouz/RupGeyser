package org.geysermc.geyser.api.event.java;

import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;

public final class ServerCodeOfConductEvent extends ConnectionEvent {
   private final String codeOfConduct;
   private boolean hasAccepted = false;

   public ServerCodeOfConductEvent(GeyserConnection connection, String codeOfConduct) {
      super(connection);
      this.codeOfConduct = codeOfConduct;
   }

   public String codeOfConduct() {
      return this.codeOfConduct;
   }

   public boolean accepted() {
      return this.hasAccepted;
   }

   public void accept() {
      this.hasAccepted = true;
   }
}
