package org.geysermc.geyser.api.event.bedrock;

import org.geysermc.event.Cancellable;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class ClientEmoteEvent extends ConnectionEvent implements Cancellable {
   private final String emoteId;
   private boolean silent;
   private boolean cancelled;

   @Internal
   public ClientEmoteEvent(GeyserConnection connection, String emoteId) {
      super(connection);
      this.emoteId = emoteId;
   }

   public String emoteId() {
      return this.emoteId;
   }

   public boolean silent() {
      return this.silent;
   }

   public void silent(boolean silent) {
      this.silent = silent;
   }

   @Override
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Override
   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }
}
