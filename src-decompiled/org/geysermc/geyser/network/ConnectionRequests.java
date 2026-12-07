package org.geysermc.geyser.network;

import java.net.InetSocketAddress;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.connection.ConnectionRequestEvent;
import org.geysermc.geyser.text.GeyserLocale;

public final class ConnectionRequests {
   private ConnectionRequests() {
   }

   public static boolean accept(GeyserImpl geyser, InetSocketAddress clientAddress, @Nullable InetSocketAddress proxyAddress) {
      String ip = geyser.config().logPlayerIpAddresses() ? String.valueOf(clientAddress) : "<IP address withheld>";
      ConnectionRequestEvent requestEvent = new ConnectionRequestEvent(clientAddress, proxyAddress);
      geyser.eventBus().fire(requestEvent);
      if (requestEvent.isCancelled()) {
         geyser.getLogger().debug("Connection request from " + ip + " was cancelled using the API!");
         return false;
      } else {
         geyser.getLogger().debug(GeyserLocale.getLocaleStringLog("geyser.network.attempt_connect", ip));
         return true;
      }
   }
}
