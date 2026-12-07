package org.geysermc.geyser.network.bedrock.nethernet;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.util.NetUtil;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.netty.channel.nethernet.NetherNetChannelFactory;
import org.cloudburstmc.netty.channel.nethernet.config.NetherChannelOption;
import org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetServerSignaling;
import org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetHTTPSignaling.Builder;
import org.cloudburstmc.netty.signaling.ProviderClient;
import org.cloudburstmc.netty.signaling.ProviderStateStore;
import org.cloudburstmc.netty.signaling.ProviderTransport;
import org.cloudburstmc.netty.signaling.ServerStatus;
import org.cloudburstmc.netty.signaling.ProviderClient.Health;
import org.cloudburstmc.netty.signaling.ProviderClient.PlayerCount;
import org.cloudburstmc.netty.signaling.ProviderClient.ProviderException;
import org.cloudburstmc.netty.signaling.provider.NativeProviderHostFactory;
import org.cloudburstmc.netty.signaling.provider.ProviderHostFactory;
import org.cloudburstmc.netty.signaling.provider.ProviderRuntimeConfiguration;
import org.cloudburstmc.netty.signaling.provider.ProviderShutdown;
import org.cloudburstmc.netty.signaling.provider.ProviderHostFactory.Host;
import org.cloudburstmc.netty.signaling.provider.ProviderRuntimeConfiguration.Settings;
import org.cloudburstmc.netty.util.nethernet.NetherNetLogging;
import org.cloudburstmc.netty.util.nethernet.SecretValue;
import org.cloudburstmc.netty.util.nethernet.ServerIdentity;
import org.cloudburstmc.netty.util.nethernet.TokenTrust;
import org.cloudburstmc.netty.util.nethernet.TrustedProxies;
import org.cloudburstmc.protocol.bedrock.BedrockPong;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.api.event.EventRegistrar;
import org.geysermc.geyser.api.event.bedrock.SessionJoinEvent;
import org.geysermc.geyser.api.network.BedrockListener;
import org.geysermc.geyser.configuration.GeyserConfig;
import org.geysermc.geyser.event.type.SessionDisconnectEventImpl;
import org.geysermc.geyser.network.BedrockPingHandler;
import org.geysermc.geyser.network.bedrock.nethernet.signaling.provider.GameOutcomeReporter;
import org.geysermc.geyser.network.bedrock.nethernet.signaling.provider.GameOutcomeTransport;
import org.geysermc.geyser.network.bedrock.nethernet.signaling.provider.GeyserStatusCollector;
import org.geysermc.geyser.network.bedrock.nethernet.signaling.provider.WardenClaimAdapter;
import org.geysermc.geyser.session.GeyserSession;
import tel.schich.libdatachannel.LibDataChannelArchDetect;
import tel.schich.libdatachannel.PeerConnectionConfiguration;

public final class NetherNetServer implements EventRegistrar {
   private static final long GUID = new Random().nextLong();
   private final GeyserImpl geyser;
   private final GeyserConfig.SignalingConfig config;
   private final int webrtcPort;
   private final int signalingPort;
   private final Path dataFolder;
   private final BedrockPingHandler pingResponder;
   private final Object providerLifecycle = new Object();
   private volatile boolean stopping;
   private volatile ProviderClient providerClient;
   private volatile ProviderShutdown providerShutdown;
   private volatile WardenClaimAdapter wardenClaim;
   private final GameOutcomeReporter gameOutcomes = new GameOutcomeReporter();
   private volatile Supplier<ServerStatus> providerStatusSupplier = this::collectServerStatus;
   private EventLoopGroup eventLoopGroup;
   private Channel netherNetChannel;
   private NetherNetChannelInitialiser providerInitialiser;
   private NetherNetServerSignaling signaling;
   private EventLoopGroup inbuiltEventLoopGroup;
   private Channel inbuiltChannel;
   private NetherNetChannelInitialiser inbuiltInitialiser;

   public NetherNetServer(GeyserImpl geyser) {
      this.geyser = geyser;
      GeyserConfig.BedrockConfig bedrock = geyser.config().bedrock();
      this.config = bedrock.signaling();
      this.webrtcPort = bedrock.webrtcPort() == 0 ? bedrock.port() : bedrock.webrtcPort();
      this.signalingPort = this.config.port();
      this.dataFolder = geyser.getBootstrap().getConfigFolder().resolve("nethernet");
      this.pingResponder = new BedrockPingHandler(geyser);
   }

   public void start() {
      GeyserConfig.SignalingConfig.Mode mode = this.config.mode();
      if (mode == GeyserConfig.SignalingConfig.Mode.NONE) {
         this.logger()
            .warning(
               "Signaling \"mode\" is set to \"none\", so Bedrock players cannot join over NetherNet. Set it to \"builtin\" in the \"signaling\" section of the config to allow them."
            );
      } else {
         boolean inbuilt = mode.builtin();
         boolean provider = mode.nxs();
         GeyserConfig.BedrockConfig listener = this.geyser.config().bedrock();
         InetAddress bindAddress = new InetSocketAddress(listener.address(), 0).getAddress();
         if (bindAddress != null && bindAddress.isLoopbackAddress()) {
            this.logger()
               .warning(
                  "The Bedrock \"address\" "
                     + listener.address()
                     + " is a loopback address which only accepts connections from this machine. NetherNet cannot work that way: every player will time out, including ones on this machine. Set \"address\" in the \"bedrock\" section to 0.0.0.0, or to this machine's local network address."
               );
         }

         if (listener.transport().raknet() && this.webrtcPort == listener.raknetPort()) {
            this.logger()
               .error(
                  "NetherNet will not start! With the \"both\" transport, RakNet and NetherNet each need their own UDP port, but both are set to "
                     + this.webrtcPort
                     + ". Set \"webrtc-port\" in the \"bedrock\" section to a different free port."
               );
         } else {
            if (inbuilt && this.signalingPort == this.geyser.config().java().port()) {
               inbuilt = false;
               String reason = "Built-in signaling cannot use port " + this.signalingPort + " because the Java server already uses it. ";
               if (!provider) {
                  provider = true;
                  this.logger()
                     .warning(
                        reason
                           + "Bedrock players can still find this server through the external signaling service at "
                           + this.config.nxs().endpoint()
                           + " instead."
                     );
               } else {
                  this.logger().warning(reason + "Only the external signaling service will be used.");
               }
            }

            try {
               LibDataChannelArchDetect.initialize();
            } catch (LinkageError var8) {
               this.logger()
                  .error(
                     "NetherNet is not available on "
                        + System.getProperty("os.name")
                        + " ("
                        + System.getProperty("os.arch")
                        + "). Bedrock players can still join over RakNet: set \"transport\" in the \"bedrock\" section of the config to \"raknet\".",
                     var8
                  );
               return;
            }

            try {
               Files.createDirectories(this.dataFolder);
            } catch (IOException var7) {
               this.logger().error("NetherNet will not start! Could not create its data folder at " + this.dataFolder + ".", var7);
               return;
            }

            this.geyser.eventBus().subscribe(this, SessionJoinEvent.class, this::onSessionJoin);
            this.geyser.eventBus().subscribe(this, SessionDisconnectEventImpl.class, event -> this.refreshProviderStatus());
            if (inbuilt) {
               this.startInbuilt();
            }

            if (provider) {
               this.startProvider();
            }
         }
      }
   }

   private void startInbuilt() {
      ServerIdentity identity;
      try {
         identity = ServerIdentity.fromPemOrCreate(this.dataFolder.resolve("identity.pem").toFile(), "Geyser-" + this.geyser.config().gameplay().serverName());
      } catch (Exception var10) {
         this.logger()
            .error(
               "Built-in signaling will not start! Could not load or create this server's identity file, "
                  + this.dataFolder.resolve("identity.pem")
                  + ". Only delete that file if it cannot be recovered: a new identity means every player has to confirm this server again.",
               var10
            );
         return;
      }

      try {
         NetherNetLogging.setNativeLogLevel("WARN");
         GeyserConfig.SignalingConfig.BuiltinConfig builtin = this.geyser.config().bedrock().signaling().builtin();
         Builder signalingBuilder = new Builder()
            .setIdentity(identity)
            .setTrustedProxies(TrustedProxies.parse(this.geyser.config().advanced().bedrock().haproxyProtocolWhitelistedIps()))
            .setProxyProtocol(this.geyser.config().advanced().bedrock().useHaproxyProtocol())
            .setAdvertisedAddresses(this.advertisedAddresses(this.geyser.config().bedrock()))
            .setTokenTrust(this.geyser.config().advanced().bedrock().validateBedrockLogin() ? TokenTrust.MINECRAFT_AUTH : TokenTrust.ANY)
            .setMotdProvider(
               (host, remoteAddress) -> {
                  BedrockPong pong = this.pingResponder.onQuery(GUID, remoteAddress);
                  return new org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetServerSignaling.PongData.Builder()
                     .setServerName(pong.motd())
                     .setProtocol(pong.protocolVersion())
                     .setVersion(pong.version())
                     .setPlayerCount(pong.playerCount())
                     .setMaxPlayerCount(pong.maximumPlayerCount())
                     .build();
               }
            );
         GeyserConfig.SignalingConfig.BuiltinConfig.HttpsConfig https = builtin.https();
         if (!https.certificate().isBlank()) {
            Path certificate = this.geyser.configDirectory().resolve(https.certificate());
            String password = SecretValue.resolve(https.password(), this.geyser.configDirectory());
            if (https.privateKey().isBlank()) {
               signalingBuilder.setHttpsKeystore(certificate.toFile(), password);
            } else {
               signalingBuilder.setHttpsPem(
                  certificate.toFile(), this.geyser.configDirectory().resolve(https.privateKey()).toFile(), password.isBlank() ? null : password
               );
            }
         }

         final BedrockListener listener = this.geyser.config().bedrock();
         boolean separateIcePort = this.webrtcPort != this.signalingPort;
         this.signaling = signalingBuilder.setIceOnLocalPort(!separateIcePort).build();
         this.inbuiltEventLoopGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
         this.inbuiltInitialiser = new NetherNetChannelInitialiser(this.geyser);
         ServerBootstrap b = new ServerBootstrap();
         ((ServerBootstrap)b.group(this.inbuiltEventLoopGroup).channelFactory(NetherNetChannelFactory.server(this.signaling)))
            .childHandler(this.inbuiltInitialiser);
         if (separateIcePort) {
            b.handler(
               new ChannelInitializer<Channel>() {
                  protected void initChannel(Channel channel) {
                     ChannelConfig options = channel.config();
                     options.setOption(
                        NetherChannelOption.NETHER_PEER_CONNECTION_CONFIG,
                        NetherNetServer.pinIce(
                           (PeerConnectionConfiguration)options.getOption(NetherChannelOption.NETHER_PEER_CONNECTION_CONFIG),
                           listener.address(),
                           NetherNetServer.this.webrtcPort
                        )
                     );
                  }
               }
            );
         }

         this.inbuiltChannel = b.bind(new InetSocketAddress(listener.address(), this.signalingPort)).sync().channel();
         String endpoint = https.certificate().isBlank()
            ? "http://" + listener.address() + ":" + this.signalingPort
            : "https:// and http:// on " + listener.address() + ":" + this.signalingPort;
         this.logger().info("Built-in signaling started on " + endpoint + (separateIcePort ? ", with NetherNet on UDP port " + this.webrtcPort : ""));
      } catch (Throwable var9) {
         this.closeInbuiltResources();
         this.logger()
            .warning(
               "Built-in signaling could not start. Make sure no other program is using TCP port "
                  + this.signalingPort
                  + ". Enable debug mode for more details."
            );
         this.logger().debug("Built-in signaling failure: " + var9);
      }
   }

   private Set<String> advertisedAddresses(GeyserConfig.BedrockConfig bedrock) {
      String property = System.getProperty("geyserAdvertiseAddresses", "");
      Set<String> configured = Arrays.stream(property.split(","))
         .map(String::trim)
         .filter(address -> !address.isEmpty())
         .collect(Collectors.toUnmodifiableSet());
      if (!configured.isEmpty()) {
         this.logger().info("Advertised addresses set from system property: " + String.join(", ", configured));
         return configured;
      } else {
         byte[] bound = NetUtil.createByteArrayFromIpAddressString(bedrock.address());

         try {
            if (bound == null || InetAddress.getByAddress(bound).isAnyLocalAddress()) {
               return Set.of();
            }
         } catch (UnknownHostException var6) {
            return Set.of();
         }

         return Set.of(bedrock.address());
      }
   }

   private static PeerConnectionConfiguration pinIce(PeerConnectionConfiguration config, String address, int port) {
      InetAddress host = new InetSocketAddress(address, port).getAddress();
      if (host != null && !host.isAnyLocalAddress()) {
         config = config.withBindAddress(host);
      }

      return config.withEnableIceUdpMux(true).withPortRangeBegin(port).withPortRangeEnd(port);
   }

   private void startProvider() {
      CompletableFuture.runAsync(
         () -> {
            ProviderStateStore store = null;
            ProviderTransport initializingTransport = null;

            try {
               try {
                  BedrockListener listener = this.geyser.config().bedrock();
                  GeyserConfig.SignalingConfig.NxsConfig nxs = this.config.nxs();
                  ProviderRuntimeConfiguration runtime = ProviderRuntimeConfiguration.resolve(
                     new Settings(nxs.endpoint(), nxs.token(), nxs.advertiseAddresses(), nxs.data()),
                     this.dataFolder,
                     listener.address(),
                     this.webrtcPort,
                     this.collectServerStatus().maxPlayers(),
                     "Geyser"
                  );
                  URI origin = runtime.origin();
                  Path statePath = runtime.stateDirectory();
                  if (this.stopping) {
                     return;
                  }

                  store = new ProviderStateStore(statePath);
                  ProviderHostFactory factory = new NativeProviderHostFactory();
                  this.eventLoopGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
                  this.providerInitialiser = new NetherNetChannelInitialiser(this.geyser, this.gameOutcomes);
                  ServerBootstrap bootstrap = new ServerBootstrap().group(this.eventLoopGroup).childHandler(this.providerInitialiser);
                  Host host = factory.open(
                        bootstrap,
                        new InetSocketAddress(runtime.bindAddress(), runtime.udpPort()),
                        Map.of(
                           "stateDirectory",
                           statePath.toAbsolutePath().toString(),
                           "profile",
                           runtime.profile(),
                           "advertisedEndpoints",
                           runtime.encodedAdvertisedEndpoints(),
                           "localDevelopment",
                           Boolean.toString(Set.of("127.0.0.1", "localhost", "[::1]").contains(origin.getHost()))
                        )
                     )
                     .toCompletableFuture()
                     .get(30L, TimeUnit.SECONDS);
                  this.netherNetChannel = host.channel();
                  ProviderTransport transport = host.transport();
                  host.warnings().forEach(message -> this.logger().warning(message));
                  if (this.stopping) {
                     transport.close();
                     this.closeNetworkResources();
                     return;
                  }

                  initializingTransport = transport;
                  ProviderTransport var33 = new GameOutcomeTransport(transport, this.gameOutcomes);
                  ProviderClient client = new ProviderClient(
                     runtime.clientConfiguration(),
                     store,
                     var33,
                     () -> this.providerStatusSupplier.get(),
                     () -> this.health(runtime.capacity()),
                     message -> this.logger().warning(message)
                  );
                  store = null;
                  initializingTransport = null;
                  synchronized (this.providerLifecycle) {
                     if (this.stopping) {
                        client.close();
                        return;
                     }

                     try {
                        this.providerShutdown = new ProviderShutdown(client::stop, this::closeNetworkResources, message -> this.logger().warning(message));
                     } catch (RuntimeException var29) {
                        client.close();
                        throw var29;
                     }

                     this.providerClient = client;
                     this.wardenClaim = new WardenClaimAdapter(client);
                  }

                  client.start().whenComplete((registration, failure) -> {
                     if (failure != null) {
                        this.logger().error("Could not register with the external signaling service: " + providerFailure(failure));
                        this.stopProvider();
                     } else {
                        this.logger().info(registrationMessage(registration));
                        this.logger().info("Player logins over NetherNet are verified by the external signaling service at " + origin.getHost() + ".");
                        WardenClaimAdapter claim = this.wardenClaim;
                        if (claim != null) {
                           claim.current().thenAccept(action -> action.ifPresent(value -> this.logger().info(value.message())));
                        }
                     }
                  });
               } catch (Throwable var31) {
                  if (initializingTransport != null) {
                     initializingTransport.close();
                  }

                  this.logger()
                     .error("Could not start the external signaling service: " + (var31 instanceof IOException ? var31.getMessage() : providerFailure(var31)));
                  this.closeNetworkResources();
               }
            } finally {
               if (store != null) {
                  try {
                     store.close();
                  } catch (IOException var28) {
                  }
               }
            }
         }
      );
   }

   private ServerStatus collectServerStatus() {
      BedrockPong pong = this.pingResponder.onQuery(GUID, new InetSocketAddress("127.0.0.1", 0));
      return GeyserStatusCollector.snapshot(pong, this.geyser.getSessionManager().size(), "", 0);
   }

   public void setServerStatus(ServerStatus snapshot) {
      this.providerStatusSupplier = () -> snapshot;
      this.refreshProviderStatus();
   }

   public void setServerStatusSupplier(Supplier<ServerStatus> supplier) {
      this.providerStatusSupplier = Objects.requireNonNull(supplier);
      this.refreshProviderStatus();
   }

   public void restoreAutomaticServerStatus() {
      this.providerStatusSupplier = this::collectServerStatus;
      this.refreshProviderStatus();
   }

   public ServerStatus serverStatus() {
      return this.providerStatusSupplier.get();
   }

   @Nullable
   public ProviderClient providerClient() {
      return this.providerClient;
   }

   private Health health(int capacity) {
      int players = this.geyser.getSessionManager().size();
      return new Health(
         true,
         true,
         capacity,
         Math.min(1.0, (double)players / (double)Math.max(1, capacity)),
         "nethernet",
         "2.11.3-SNAPSHOT (git-master-916f0fb)",
         new PlayerCount(players, System.currentTimeMillis())
      );
   }

   private static String registrationMessage(JsonObject registration) {
      String instanceId = registration.get("instanceId").getAsString();
      JsonElement address = registration.get("publicAddress");
      return address != null && !address.isJsonNull()
         ? "Registered with the external signaling service. Players can join at " + address.getAsString() + " (instance " + instanceId + ")."
         : "Registered with the external signaling service (instance " + instanceId + "). The addresses players join with are managed by the service.";
   }

   @Nullable
   public WardenClaimAdapter wardenClaim() {
      return this.wardenClaim;
   }

   @Nullable
   public Channel providerChannel() {
      return this.netherNetChannel;
   }

   public GameOutcomeReporter gameOutcomes() {
      return this.gameOutcomes;
   }

   public static String providerFailure(Throwable failure) {
      while (failure.getCause() != null && (failure instanceof CompletionException || failure instanceof ExecutionException)) {
         failure = failure.getCause();
      }

      return failure instanceof ProviderException ? failure.getMessage() : failure.getClass().getSimpleName();
   }

   private void refreshProviderStatus() {
      ProviderClient client = this.providerClient;
      if (client != null) {
         client.requestStatusRefresh();
      }
   }

   private void onSessionJoin(SessionJoinEvent event) {
      if (event.connection() instanceof GeyserSession session && !session.getUpstream().getSession().isSubClient()) {
         this.gameOutcomes.joined(session.getUpstream().getSession().getPeer().getChannel());
      }

      this.refreshProviderStatus();
   }

   public void shutdown() {
      synchronized (this.providerLifecycle) {
         if (!this.stopping) {
            this.stopping = true;
            this.geyser.eventBus().unregisterAll(this);
            this.closeInbuiltResources();
            this.stopProvider();
         }
      }
   }

   private void stopProvider() {
      synchronized (this.providerLifecycle) {
         if (this.providerShutdown != null) {
            this.providerShutdown.close();
            this.providerShutdown = null;
         } else {
            this.closeNetworkResources();
         }

         this.providerClient = null;
         this.wardenClaim = null;
      }
   }

   private void closeInbuiltResources() {
      if (this.inbuiltChannel != null) {
         this.inbuiltChannel.close();
      }

      if (this.signaling != null) {
         this.signaling.close();
      }

      if (this.inbuiltEventLoopGroup != null) {
         this.inbuiltEventLoopGroup.shutdownGracefully();
      }

      if (this.inbuiltInitialiser != null) {
         this.inbuiltInitialiser.getEventLoopGroup().shutdownGracefully();
      }
   }

   private void closeNetworkResources() {
      if (this.netherNetChannel != null) {
         this.netherNetChannel.close();
      }

      if (this.eventLoopGroup != null) {
         this.eventLoopGroup.shutdownGracefully();
      }

      if (this.providerInitialiser != null) {
         this.providerInitialiser.getEventLoopGroup().shutdownGracefully();
      }
   }

   private GeyserLogger logger() {
      return this.geyser.getLogger();
   }
}
