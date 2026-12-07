package org.geysermc.geyser.event.type;

import java.net.InetSocketAddress;
import java.util.Objects;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.BedrockPong;
import org.geysermc.geyser.api.event.connection.GeyserBedrockPingEvent;

public class GeyserBedrockPingEventImpl implements GeyserBedrockPingEvent {
   private final InetSocketAddress address;
   private final BedrockPong pong;

   public GeyserBedrockPingEventImpl(BedrockPong pong, InetSocketAddress address) {
      this.address = address;
      this.pong = pong;
   }

   @Override
   public void primaryMotd(@NonNull String primary) {
      this.pong.motd(Objects.requireNonNull(primary, "Primary MOTD cannot be null"));
   }

   @Override
   public void secondaryMotd(@NonNull String secondary) {
      this.pong.subMotd(Objects.requireNonNull(secondary, "Secondary MOTD cannot be null"));
   }

   @Override
   public void playerCount(int count) {
      if (count < 0) {
         throw new IllegalArgumentException("Player count cannot be below 0");
      } else {
         this.pong.playerCount(count);
      }
   }

   @Override
   public void maxPlayerCount(int max) {
      if (max < 1) {
         throw new IllegalArgumentException("Max player count cannot be below 1");
      } else {
         this.pong.maximumPlayerCount(max);
      }
   }

   @Nullable
   @Override
   public String primaryMotd() {
      return this.pong.motd();
   }

   @Nullable
   @Override
   public String secondaryMotd() {
      return this.pong.subMotd();
   }

   @NonNegative
   @Override
   public int playerCount() {
      return this.pong.playerCount();
   }

   @Override
   public int maxPlayerCount() {
      return this.pong.maximumPlayerCount();
   }

   @NonNull
   @Override
   public InetSocketAddress address() {
      return this.address;
   }
}
