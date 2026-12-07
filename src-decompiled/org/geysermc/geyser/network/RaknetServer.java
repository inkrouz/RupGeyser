package org.geysermc.geyser.network;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.kqueue.KQueue;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.channel.uring.IoUring;
import io.netty.util.concurrent.DefaultThreadFactory;
import io.netty.util.concurrent.Future;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import lombok.Generated;
import org.cloudburstmc.netty.channel.raknet.RakChannelFactory;
import org.cloudburstmc.netty.channel.raknet.config.DefaultRakServerThrottle;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.cloudburstmc.netty.channel.raknet.config.RakServerCookieMode;
import org.cloudburstmc.netty.util.nethernet.TrustedProxies;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.network.bedrock.raknet.Bootstraps;
import org.geysermc.geyser.network.bedrock.raknet.RakConnectionRequestHandler;
import org.geysermc.geyser.network.bedrock.raknet.RakPingHandler;
import org.geysermc.geyser.network.bedrock.raknet.RakServerInitializer;
import org.geysermc.mcprotocollib.network.helper.TransportHelper;
import org.geysermc.mcprotocollib.network.helper.TransportHelper.TransportType;

public final class RaknetServer {
   private static final TransportType TRANSPORT = TransportHelper.TRANSPORT_TYPE;
   private static final int SHUTDOWN_QUIET_PERIOD_MS = 100;
   private static final int SHUTDOWN_TIMEOUT_MS = 500;
   private final GeyserImpl geyser;
   private EventLoopGroup group;
   private EventLoopGroup childGroup;
   private final ServerBootstrap bootstrap;
   private EventLoopGroup playerGroup;
   private int listenCount;
   private ChannelFuture[] bootstrapFutures;
   private int connectionAttempts = 0;
   private final BedrockPingHandler pingResponder;

   public RaknetServer(GeyserImpl geyser, int threadCount) {
      this.geyser = geyser;
      this.listenCount = Bootstraps.isReusePortAvailable() ? Integer.getInteger("Geyser.ListenCount", 1) : 1;
      GeyserImpl.getInstance().getLogger().debug("Listen thread count: " + this.listenCount);
      this.group = TRANSPORT.eventLoopGroupFactory().apply(this.listenCount, new DefaultThreadFactory("GeyserServer", true));
      this.childGroup = TRANSPORT.eventLoopGroupFactory().apply(threadCount, new DefaultThreadFactory("GeyserServerChild", true));
      this.bootstrap = this.createBootstrap();
      if (this.listenCount > 1 && !Bootstraps.setupBootstrap(this.bootstrap, TRANSPORT)) {
         this.listenCount = 1;
      }

      this.pingResponder = new BedrockPingHandler(geyser);
   }

   public CompletableFuture<Void> bind(InetSocketAddress address) {
      this.bootstrapFutures = new ChannelFuture[this.listenCount];

      for (int i = 0; i < this.listenCount; i++) {
         ChannelFuture future = this.bootstrap.bind(address);
         this.modifyHandlers(future);
         this.bootstrapFutures[i] = future;
      }

      return Bootstraps.allOf(this.bootstrapFutures);
   }

   private void modifyHandlers(ChannelFuture future) {
      future.addListener(
         (ChannelFutureListener)f -> {
            if (!f.isSuccess()) {
               GeyserImpl.getInstance().getLogger().warning("Not modifying handlers due to exception: " + f.cause());
            } else {
               Channel channel = f.channel();
               channel.pipeline()
                  .addBefore("rak-offline-handler", "rak-connection-request-handler", new RakConnectionRequestHandler(this))
                  .addAfter("rak-offline-handler", "rak-ping-handler", new RakPingHandler(this.pingResponder));
            }
         }
      );
   }

   public void shutdown() {
      try {
         Future<?> futureChildGroup = this.childGroup.shutdownGracefully(100L, 500L, TimeUnit.MILLISECONDS);
         this.childGroup = null;
         Future<?> futureGroup = this.group.shutdownGracefully(100L, 500L, TimeUnit.MILLISECONDS);
         this.group = null;
         Future<?> futurePlayerGroup = this.playerGroup.shutdownGracefully(100L, 500L, TimeUnit.MILLISECONDS);
         this.playerGroup = null;
         futureChildGroup.sync();
         futureGroup.sync();
         futurePlayerGroup.sync();
      } catch (InterruptedException var5) {
         GeyserImpl.getInstance().getLogger().severe("Exception in shutdown process", var5);
      }

      for (ChannelFuture f : this.bootstrapFutures) {
         f.channel().closeFuture().syncUninterruptibly();
      }
   }

   private ServerBootstrap createBootstrap() {
      if (this.geyser.config().debugMode()) {
         this.geyser.getLogger().debug("Transport type: " + TRANSPORT.method().name());
         if (TRANSPORT.datagramChannelClass() == NioDatagramChannel.class) {
            if (System.getProperties().contains("disableNativeEventLoop")) {
               this.geyser.getLogger().debug("EventLoop type is NIO because native event loops are disabled.");
            } else {
               this.geyser.getLogger().debug("Reason for no Epoll: " + throwableOrCaught(() -> Epoll.unavailabilityCause()));
               this.geyser.getLogger().debug("Reason for no KQueue: " + throwableOrCaught(() -> KQueue.unavailabilityCause()));
               this.geyser.getLogger().debug("Reason for no IoUring: " + throwableOrCaught(() -> IoUring.unavailabilityCause()));
            }
         }
      }

      this.geyser.getLogger().debug("Setting MTU to " + this.geyser.config().advanced().bedrock().mtu());
      int rakPacketLimit = positivePropOrDefault("Geyser.RakPacketLimit", 120);
      this.geyser.getLogger().debug("Setting RakNet packet limit to " + rakPacketLimit);
      int rakGlobalPacketLimit = positivePropOrDefault("Geyser.RakGlobalPacketLimit", 100000);
      this.geyser.getLogger().debug("Setting RakNet global packet limit to " + rakGlobalPacketLimit);
      boolean rakSendCookie = Boolean.parseBoolean(System.getProperty("Geyser.RakSendCookie", "true"));
      this.geyser.getLogger().debug("Setting RakNet send cookie to " + rakSendCookie);
      int maxConnectionsPerAddress = positivePropOrDefault("Geyser.MaxConnectionsPerAddress", 10);
      this.geyser.getLogger().debug("Setting max connections per address to " + maxConnectionsPerAddress);
      boolean rakRateLimitingDisabled = Boolean.parseBoolean(
         System.getProperty("Geyser.RakRateLimitingDisabled", Boolean.toString(this.geyser.config().advanced().bedrock().useWaterdogpeForwarding()))
      );
      this.geyser.getLogger().debug("Disabling RakNet rate limiting " + rakRateLimitingDisabled);
      RakServerInitializer serverInitializer = new RakServerInitializer(this.geyser, rakSendCookie);
      this.playerGroup = serverInitializer.getEventLoopGroup();
      return ((ServerBootstrap)((ServerBootstrap)((ServerBootstrap)((ServerBootstrap)((ServerBootstrap)((ServerBootstrap)((ServerBootstrap)((ServerBootstrap)new ServerBootstrap()
                                 .channelFactory(RakChannelFactory.server(TRANSPORT.datagramChannelClass())))
                              .group(this.group, this.childGroup)
                              .option(RakChannelOption.RAK_HANDLE_PING, true))
                           .option(RakChannelOption.RAK_MAX_MTU, this.geyser.config().advanced().bedrock().mtu()))
                        .option(RakChannelOption.RAK_PACKET_LIMIT, rakRateLimitingDisabled ? 0 : rakPacketLimit))
                     .option(RakChannelOption.RAK_GLOBAL_PACKET_LIMIT, rakGlobalPacketLimit))
                  .option(RakChannelOption.RAK_SERVER_COOKIE_MODE, rakSendCookie ? RakServerCookieMode.ACTIVE : RakServerCookieMode.INVALID))
               .option(RakChannelOption.RAK_PROXY_PROTOCOL, this.geyser.config().advanced().bedrock().useHaproxyProtocol()))
            .option(RakChannelOption.RAK_THROTTLE, rakRateLimitingDisabled ? null : new DefaultRakServerThrottle(maxConnectionsPerAddress, 4000L, 3)))
         .childHandler(serverInitializer);
   }

   public boolean onConnectionRequest(InetSocketAddress inetSocketAddress, InetSocketAddress clientAddress) {
      List<String> allowedProxyIPs = this.geyser.config().advanced().bedrock().haproxyProtocolWhitelistedIps();
      if (this.geyser.config().advanced().bedrock().useHaproxyProtocol()
         && !allowedProxyIPs.isEmpty()
         && !TrustedProxies.parse(this.geyser.config().advanced().bedrock().haproxyProtocolWhitelistedIps()).contains(inetSocketAddress.getAddress())) {
         this.connectionAttempts++;
         return false;
      } else {
         this.connectionAttempts++;
         return ConnectionRequests.accept(this.geyser, clientAddress, this.geyser.config().advanced().bedrock().useHaproxyProtocol() ? inetSocketAddress : null);
      }
   }

   private static Throwable throwableOrCaught(Supplier<Throwable> supplier) {
      try {
         return supplier.get();
      } catch (Throwable var2) {
         return var2;
      }
   }

   private static int positivePropOrDefault(String property, int defaultValue) {
      String value = System.getProperty(property);

      try {
         int parsed = value != null ? Integer.parseInt(value) : defaultValue;
         if (parsed < 1) {
            GeyserImpl.getInstance().getLogger().warning("Non-postive integer value for " + property + ": " + value + ". Using default value: " + defaultValue);
            return defaultValue;
         } else {
            return parsed;
         }
      } catch (NumberFormatException var4) {
         GeyserImpl.getInstance().getLogger().warning("Invalid integer value for " + property + ": " + value + ". Using default value: " + defaultValue);
         return defaultValue;
      }
   }

   @Generated
   public int getConnectionAttempts() {
      return this.connectionAttempts;
   }
}
