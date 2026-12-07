package org.geysermc.geyser.api.event.java;

import java.util.Map;
import org.checkerframework.common.value.qual.IntRange;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;
import org.jspecify.annotations.Nullable;

public final class ServerTransferEvent extends ConnectionEvent {
   private final String host;
   private final int port;
   @Nullable
   private String bedrockHost;
   private int bedrockPort;
   private final Map<String, byte[]> cookies;

   public ServerTransferEvent(GeyserConnection connection, String host, int port, Map<String, byte[]> cookies) {
      super(connection);
      this.host = host;
      this.port = port;
      this.cookies = cookies;
      this.bedrockHost = null;
      this.bedrockPort = -1;
   }

   public String host() {
      return this.host;
   }

   public int port() {
      return this.port;
   }

   @Nullable
   public String bedrockHost() {
      return this.bedrockHost;
   }

   public int bedrockPort() {
      return this.bedrockPort;
   }

   public void bedrockHost(@Nullable String host) {
      if (host != null && !host.isBlank()) {
         this.bedrockHost = host;
      } else {
         throw new IllegalArgumentException("Server address cannot be null or blank");
      }
   }

   public void bedrockPort(@IntRange(from = 0L,to = 65535L) int port) {
      if (port >= 0 && port <= 65535) {
         this.bedrockPort = port;
      } else {
         throw new IllegalArgumentException("Server port must be between 0 and 65535, was " + port);
      }
   }

   public Map<String, byte[]> cookies() {
      return this.cookies;
   }
}
