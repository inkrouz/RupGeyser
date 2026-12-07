package org.geysermc.geyser.api.network;

public interface BedrockListener {
   String address();

   int port();

   int broadcastPort();

   String primaryMotd();

   String secondaryMotd();

   String serverName();
}
