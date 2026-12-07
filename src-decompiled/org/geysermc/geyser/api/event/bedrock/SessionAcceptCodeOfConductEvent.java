package org.geysermc.geyser.api.event.bedrock;

import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;

public class SessionAcceptCodeOfConductEvent extends ConnectionEvent {
   private final String codeOfConduct;
   private boolean skipSaving = false;

   public SessionAcceptCodeOfConductEvent(GeyserConnection connection, String codeOfConduct) {
      super(connection);
      this.codeOfConduct = codeOfConduct;
   }

   public String codeOfConduct() {
      return this.codeOfConduct;
   }

   public boolean shouldSkipSaving() {
      return this.skipSaving;
   }

   public void skipSaving() {
      this.skipSaving = true;
   }
}
