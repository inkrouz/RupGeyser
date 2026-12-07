package org.geysermc.geyser.api.event.connection;

import java.net.InetSocketAddress;
import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.event.Event;
import org.jspecify.annotations.Nullable;

public interface GeyserBedrockPingEvent extends Event {
   void primaryMotd(String primary);

   void secondaryMotd(String secondary);

   void playerCount(int count);

   void maxPlayerCount(int max);

   @Nullable
   String primaryMotd();

   @Nullable
   String secondaryMotd();

   @NonNegative
   int playerCount();

   int maxPlayerCount();

   InetSocketAddress address();
}
