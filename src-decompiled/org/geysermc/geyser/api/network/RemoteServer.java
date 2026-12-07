package org.geysermc.geyser.api.network;

public interface RemoteServer {
   String address();

   int port();

   int protocolVersion();

   String minecraftVersion();

   AuthType authType();

   boolean resolveSrv();
}
