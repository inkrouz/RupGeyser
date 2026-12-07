package org.geysermc.geyser.network;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.cloudburstmc.protocol.bedrock.BedrockPong;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.command.defaults.ConnectionTestCommand;
import org.geysermc.geyser.configuration.GeyserConfig;
import org.geysermc.geyser.event.type.GeyserBedrockPingEventImpl;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.ping.GeyserPingInfo;
import org.geysermc.geyser.ping.IGeyserPingPassthrough;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.translator.text.MessageTranslator;

public final class BedrockPingHandler {
   private static final boolean PRINT_DEBUG_PINGS = Boolean.parseBoolean(System.getProperty("Geyser.PrintPingsInDebugMode", "true"));
   private static final String PING_VERSION = GameProtocol.DEFAULT_BEDROCK_VERSION;
   private static final int PING_VERSION_BYTES_LENGTH = PING_VERSION.getBytes(StandardCharsets.UTF_8).length;
   private static final int BRAND_BYTES_LENGTH = "Geyser".getBytes(StandardCharsets.UTF_8).length;
   private static final int MAGIC_RAKNET_LENGTH = 338;
   private final GeyserImpl geyser;
   private final int broadcastPort;

   public BedrockPingHandler(GeyserImpl geyser) {
      this.geyser = geyser;
      this.broadcastPort = geyser.config().advanced().bedrock().broadcastPort();
   }

   public BedrockPong onQuery(long serverId, InetSocketAddress inetSocketAddress) {
      if (this.geyser.config().debugMode() && PRINT_DEBUG_PINGS) {
         String ip = this.geyser.config().logPlayerIpAddresses() ? inetSocketAddress.toString() : "<IP address withheld>";
         this.geyser.getLogger().debug(GeyserLocale.getLocaleStringLog("geyser.network.pinged", ip));
      }

      GeyserConfig config = this.geyser.config();
      GeyserPingInfo pingInfo = null;
      if (config.motd().passthroughMotd() || config.motd().passthroughPlayerCounts()) {
         IGeyserPingPassthrough pingPassthrough = this.geyser.getBootstrap().getGeyserPingPassthrough();
         if (pingPassthrough != null) {
            pingInfo = pingPassthrough.getPingInformation(inetSocketAddress);
         }
      }

      BedrockPong pong = new BedrockPong()
         .edition("MCPE")
         .gameType("Survival")
         .nintendoLimited(false)
         .protocolVersion(GameProtocol.DEFAULT_BEDROCK_PROTOCOL)
         .version(PING_VERSION)
         .ipv4Port(this.broadcastPort)
         .ipv6Port(this.broadcastPort)
         .serverId(serverId);
      if (config.motd().passthroughMotd() && pingInfo != null && pingInfo.getDescription() != null) {
         String[] motd = MessageTranslator.convertToPlainTextLenient(pingInfo.getDescription(), GeyserLocale.getDefaultLocale()).split("\n");
         String mainMotd = motd.length > 0 ? motd[0] : config.motd().primaryMotd();
         String subMotd = motd.length > 1 ? motd[1] : config.motd().secondaryMotd();
         pong.motd(mainMotd.trim());
         pong.subMotd(subMotd.trim());
      } else {
         pong.motd(config.motd().primaryMotd());
         pong.subMotd(config.motd().secondaryMotd());
      }

      if (config.motd().passthroughPlayerCounts() && pingInfo != null) {
         pong.playerCount(pingInfo.getPlayers().getOnline());
         pong.maximumPlayerCount(pingInfo.getPlayers().getMax());
      } else {
         pong.playerCount(this.geyser.getSessionManager().getSessions().size());
         pong.maximumPlayerCount(config.motd().maxPlayers());
      }

      this.geyser.eventBus().fire(new GeyserBedrockPingEventImpl(pong, inetSocketAddress));
      pong.motd(pong.motd().replace(';', ':'));
      pong.subMotd(pong.subMotd().replace(';', ':'));
      if (pong.motd() == null || pong.motd().isBlank()) {
         pong.motd("Geyser");
      }

      if (pong.subMotd() == null || pong.subMotd().isBlank()) {
         pong.subMotd("Geyser");
      }

      if (ConnectionTestCommand.CONNECTION_TEST_MOTD != null) {
         pong.motd(ConnectionTestCommand.CONNECTION_TEST_MOTD);
         pong.subMotd("Geyser");
      }

      byte[] motdArray = pong.motd().getBytes(StandardCharsets.UTF_8);
      int subMotdLength = pong.subMotd().getBytes(StandardCharsets.UTF_8).length;
      if (motdArray.length + subMotdLength > 338 - PING_VERSION_BYTES_LENGTH) {
         if (subMotdLength > BRAND_BYTES_LENGTH) {
            pong.subMotd("Geyser");
            subMotdLength = BRAND_BYTES_LENGTH;
         }

         if (motdArray.length > 338 - PING_VERSION_BYTES_LENGTH - subMotdLength) {
            byte[] newMotdArray = new byte[338 - PING_VERSION_BYTES_LENGTH - subMotdLength];
            System.arraycopy(motdArray, 0, newMotdArray, 0, newMotdArray.length);
            pong.motd(new String(newMotdArray, StandardCharsets.UTF_8));
         }
      }

      if (pong.playerCount() >= pong.maximumPlayerCount()) {
         pong.maximumPlayerCount(pong.playerCount() + 1);
      }

      return pong;
   }
}
