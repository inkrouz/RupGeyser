package org.geysermc.geyser.api.event.bedrock;

import java.util.Map;
import java.util.Objects;
import org.geysermc.event.Cancellable;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;
import org.geysermc.geyser.api.network.RemoteServer;
import org.jspecify.annotations.Nullable;

public final class SessionLoginEvent extends ConnectionEvent implements Cancellable {
   private RemoteServer remoteServer;
   private boolean cancelled;
   @Nullable
   private String disconnectReason;
   private Map<String, byte[]> cookies;
   private boolean transferring;

   public SessionLoginEvent(GeyserConnection connection, RemoteServer remoteServer, Map<String, byte[]> cookies) {
      super(connection);
      this.remoteServer = remoteServer;
      this.cookies = cookies;
      this.transferring = false;
   }

   @Override
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Override
   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }

   public void setCancelled(boolean cancelled, String disconnectReason) {
      this.cancelled = cancelled;
      this.disconnectReason = disconnectReason;
   }

   @Nullable
   public String disconnectReason() {
      return this.disconnectReason;
   }

   public RemoteServer remoteServer() {
      return this.remoteServer;
   }

   public void remoteServer(RemoteServer remoteServer) {
      this.remoteServer = remoteServer;
   }

   public void cookies(Map<String, byte[]> cookies) {
      Objects.requireNonNull(cookies);
      this.cookies = cookies;
   }

   public Map<String, byte[]> cookies() {
      return this.cookies;
   }

   public void transferring(boolean transferring) {
      this.transferring = transferring;
   }

   public boolean transferring() {
      return this.transferring;
   }
}
