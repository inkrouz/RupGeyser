package org.geysermc.geyser.api.event.connection;

import java.net.InetSocketAddress;
import org.geysermc.event.Cancellable;
import org.geysermc.event.Event;
import org.jspecify.annotations.Nullable;

public final class ConnectionRequestEvent implements Event, Cancellable {
   private boolean cancelled;
   private final InetSocketAddress ip;
   @Nullable
   private final InetSocketAddress proxyIp;

   public ConnectionRequestEvent(InetSocketAddress ip, @Nullable InetSocketAddress proxyIp) {
      this.ip = ip;
      this.proxyIp = proxyIp;
   }

   @Deprecated(
      forRemoval = true
   )
   public InetSocketAddress getInetSocketAddress() {
      return this.ip;
   }

   @Deprecated(
      forRemoval = true
   )
   @Nullable
   public InetSocketAddress getProxyIp() {
      return this.proxyIp;
   }

   public InetSocketAddress inetSocketAddress() {
      return this.ip;
   }

   @Nullable
   public InetSocketAddress proxyIp() {
      return this.proxyIp;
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
