package org.geysermc.geyser.network.bedrock.nethernet.signaling.provider;

import org.cloudburstmc.netty.signaling.ServerStatus;
import org.cloudburstmc.protocol.bedrock.BedrockPong;

public final class GeyserStatusCollector {
   private GeyserStatusCollector() {
   }

   public static ServerStatus snapshot(BedrockPong pong, int sessions, String level, int gameType) {
      return new ServerStatus(pong.motd(), pong.protocolVersion(), pong.version(), level, sessions, pong.maximumPlayerCount(), gameType);
   }
}
