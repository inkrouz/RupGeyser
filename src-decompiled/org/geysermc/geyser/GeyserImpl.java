package org.geysermc.geyser;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.netty.channel.epoll.Epoll;
import io.netty.util.NettyRuntime;
import io.netty.util.concurrent.DefaultThreadFactory;
import io.netty.util.internal.SystemPropertyUtil;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.security.Key;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import net.raphimc.minecraftauth.msa.model.MsaApplicationConfig;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.netty.util.nethernet.TrustedProxies;
import org.cloudburstmc.protocol.bedrock.util.EncryptionUtils;
import org.geysermc.api.Geyser;
import org.geysermc.cumulus.form.Form;
import org.geysermc.cumulus.form.util.FormBuilder;
import org.geysermc.erosion.packet.Packets;
import org.geysermc.floodgate.crypto.AesCipher;
import org.geysermc.floodgate.crypto.AesKeyProducer;
import org.geysermc.floodgate.crypto.Base64Topping;
import org.geysermc.floodgate.crypto.FloodgateCipher;
import org.geysermc.floodgate.news.NewsItemAction;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.command.CommandSource;
import org.geysermc.geyser.api.event.EventRegistrar;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomBlocksEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomItemsEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserPostInitializeEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserPostReloadEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserPreInitializeEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserPreReloadEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserRegisterPermissionsEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserShutdownEvent;
import org.geysermc.geyser.api.network.AuthType;
import org.geysermc.geyser.api.network.BedrockListener;
import org.geysermc.geyser.api.network.RemoteServer;
import org.geysermc.geyser.api.util.MinecraftVersion;
import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.command.CommandRegistry;
import org.geysermc.geyser.configuration.GeyserConfig;
import org.geysermc.geyser.configuration.GeyserPluginConfig;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.erosion.UnixSocketClientListener;
import org.geysermc.geyser.event.GeyserEventBus;
import org.geysermc.geyser.event.type.SessionDisconnectEventImpl;
import org.geysermc.geyser.extension.GeyserExtensionManager;
import org.geysermc.geyser.impl.MinecraftVersionImpl;
import org.geysermc.geyser.level.BedrockDimension;
import org.geysermc.geyser.level.WorldManager;
import org.geysermc.geyser.network.RaknetServer;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.network.bedrock.nethernet.NetherNetServer;
import org.geysermc.geyser.ping.GeyserLegacyPingPassthrough;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.geyser.platform.spigot.shaded.org.bstats.MetricsBase;
import org.geysermc.geyser.platform.spigot.shaded.org.bstats.charts.AdvancedPie;
import org.geysermc.geyser.platform.spigot.shaded.org.bstats.charts.DrilldownPie;
import org.geysermc.geyser.platform.spigot.shaded.org.bstats.charts.SimplePie;
import org.geysermc.geyser.platform.spigot.shaded.org.bstats.charts.SingleLineChart;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.loader.ResourcePackLoader;
import org.geysermc.geyser.registry.mappings.BuiltInMappings;
import org.geysermc.geyser.registry.provider.ProviderSupplier;
import org.geysermc.geyser.scoreboard.ScoreboardUpdater;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.PendingMicrosoftAuthentication;
import org.geysermc.geyser.session.SessionDisconnectListener;
import org.geysermc.geyser.session.SessionManager;
import org.geysermc.geyser.session.cache.RegistryCache;
import org.geysermc.geyser.skin.FloodgateSkinUploader;
import org.geysermc.geyser.skin.ProvidedSkins;
import org.geysermc.geyser.skin.SkinProvider;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.AssetUtils;
import org.geysermc.geyser.util.CodeOfConductManager;
import org.geysermc.geyser.util.InternalPlatformType;
import org.geysermc.geyser.util.JsonUtils;
import org.geysermc.geyser.util.NewsHandler;
import org.geysermc.geyser.util.VersionCheckUtils;
import org.geysermc.geyser.util.WebUtils;
import org.geysermc.geyser.util.metrics.MetricsPlatform;

public class GeyserImpl implements GeyserApi, EventRegistrar {
   public static final Gson GSON = JsonUtils.createGson();
   public static final String NAME = "Geyser";
   public static final String DEV_BUILD_MESSAGE = "Вы используете тестовую сборку Geyser-Spigot сервера LiteWay. Телеграмм разработчика — xDark1sNet";
   public static final String GIT_VERSION = "git-master-916f0fb";
   public static final String VERSION = "2.11.3-SNAPSHOT (git-master-916f0fb)";
   public static final String BUILD_NUMBER = "-1";
   public static final String BRANCH = "master";
   public static final String COMMIT = "916f0fb873d2e2624dbb7934b47ec6d41cfdace9";
   public static final String REPOSITORY = "";
   public static final boolean IS_DEV = BuildData.isDevBuild();
   public static final MsaApplicationConfig OAUTH_CONFIG = new MsaApplicationConfig(
      "204cefd1-4818-4de1-b98d-513fae875d88", "XboxLive.signin XboxLive.offline_access"
   );
   private static final Pattern IP_REGEX = Pattern.compile("\\b\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\b");
   private final SessionManager sessionManager = new SessionManager();
   private FloodgateCipher cipher;
   @Nullable
   private FloodgateSkinUploader skinUploader;
   private NewsHandler newsHandler;
   private UnixSocketClientListener erosionUnixListener;
   private volatile boolean shuttingDown = false;
   private ScheduledExecutorService scheduledThread;
   private ScoreboardUpdater scoreboardUpdater;
   private RaknetServer geyserServer;
   private NetherNetServer netherNetServer;
   private final GeyserBootstrap bootstrap;
   private final GeyserEventBus eventBus;
   private final GeyserExtensionManager extensionManager;
   private MetricsBase metrics;
   private PendingMicrosoftAuthentication pendingMicrosoftAuthentication;
   private Map<String, String> savedAuthChains;
   private static GeyserImpl instance;
   private boolean isReloading;
   private boolean isEnabled;

   private GeyserImpl(GeyserBootstrap bootstrap) {
      instance = this;
      Geyser.set(this);
      this.bootstrap = bootstrap;
      this.eventBus = new GeyserEventBus();
      this.extensionManager = new GeyserExtensionManager();
      GeyserLocale.finalizeDefaultLocale(this);
      this.extensionManager.init();
      this.eventBus.fire(new GeyserPreInitializeEvent(this.extensionManager, this.eventBus));
   }

   public void initialize() {
      if (this.config().advanced().bedrock().validateBedrockLogin()) {
         try {
            EncryptionUtils.getMojangPublicKey();
         } catch (Throwable var8) {
            getInstance()
               .getLogger()
               .error("Unable to set up encryption! This can be caused by your internet connection or the Minecraft api being unreachable. ", var8);
            this.disable();
            return;
         }
      }

      long startupTime = System.currentTimeMillis();
      GeyserLogger logger = this.bootstrap.getGeyserLogger();
      logger.info("******************************************");
      logger.info("");
      logger.info(GeyserLocale.getLocaleStringLog("geyser.core.load", "Geyser", "2.11.3-SNAPSHOT (git-master-916f0fb)"));
      logger.info("");
      if (IS_DEV) {
         logger.info("Вы используете тестовую сборку Geyser-Spigot сервера LiteWay. Телеграмм разработчика — xDark1sNet");
         logger.info("");
      }

      logger.info("******************************************");
      this.eventBus.subscribe(this, GeyserDefineCustomBlocksEvent.class, BuiltInMappings::registerBlocks);
      this.eventBus.subscribe(this, GeyserDefineCustomItemsEvent.class, BuiltInMappings::registerItems);
      Registries.load();
      BlockRegistries.populate();
      Registries.populate();
      RegistryCache.init();
      VanillaEntities.init();
      MessageTranslator.init();
      AssetUtils.generateAssetCache().whenComplete((aVoid, ex) -> {
         if (ex == null) {
            MinecraftLocale.downloadDeprecations();
            MinecraftLocale.ensureEN_US();
            ProvidedSkins.init();
            CompletableFuture.runAsync(AssetUtils::downloadAndRunClientJarTasks);
         }
      });
      this.eventBus.subscribe(this, GeyserRegisterPermissionsEvent.class, Permissions::register);
      this.eventBus.subscribe(this, SessionDisconnectEventImpl.class, SessionDisconnectListener::onSessionDisconnect);
      this.startInstance();
      GeyserConfig config = this.bootstrap.config();
      double completeTime = (double)(System.currentTimeMillis() - startupTime) / 1000.0;
      String message = GeyserLocale.getLocaleStringLog("geyser.core.finish.done", new DecimalFormat("#.###").format(completeTime));
      message = message + " " + GeyserLocale.getLocaleStringLog("geyser.core.finish.console");
      logger.info(message);
      if (this.platformType() == PlatformType.STANDALONE) {
         if (config.java().authType() != AuthType.FLOODGATE) {
            logger.warning(GeyserLocale.getLocaleStringLog("geyser.core.movement_warn"));
         }
      } else if (config.java().authType() == AuthType.FLOODGATE) {
         VersionCheckUtils.checkForOutdatedFloodgate(logger);
      }

      VersionCheckUtils.checkForOutdatedJava(logger);
   }

   private void startInstance() {
      this.scheduledThread = Executors.newSingleThreadScheduledExecutor(new DefaultThreadFactory("Geyser Scheduled Thread"));
      if (this.isReloading) {
         GeyserLocale.finalizeDefaultLocale(this);
      } else {
         CodeOfConductManager.load();
      }

      GeyserLogger logger = this.bootstrap.getGeyserLogger();
      GeyserConfig config = this.bootstrap.config();
      this.scoreboardUpdater = ScoreboardUpdater.init();
      SkinProvider.registerCacheImageTask(this);
      Registries.RESOURCE_PACKS.load();
      Registries.WAYPOINT_STYLE_MAPPINGS.load();
      if (config.advanced().bedrock().useHaproxyProtocol()) {
         logger.warning("Geyser is configured to expect HAProxy protocol for incoming Bedrock connections.");
         logger.warning(
            "If you do not know what this is, open the Geyser config, and set \"use-haproxy-protocol\" under the  \"advanced/bedrock\" section to \"false\"."
         );
      }

      if (config.advanced().java().useHaproxyProtocol()) {
         logger.warning("Geyser is configured to use proxy protocol when connecting to the Java server.");
         logger.warning(
            "If you do not know what this is, open the Geyser config, and set \"use-haproxy-protocol\" under the  \"advanced/java\" section to \"false\"."
         );
      }

      if (!config.advanced().bedrock().validateBedrockLogin()) {
         logger.error("XBOX AUTHENTICATION IS DISABLED ON THIS GEYSER INSTANCE!");
         logger.error("While this allows using Bedrock edition proxies, it also opens up the ability for hackers to connect with any username they choose.");
         logger.error("To change this, set \"disable-xbox-auth\" to \"false\" in Geyser's config file.");
      }

      this.pendingMicrosoftAuthentication = new PendingMicrosoftAuthentication(config.pendingAuthenticationTimeout());
      Packets.initGeyser();
      BedrockDimension.changeBedrockNetherId(config.gameplay().netherRoofWorkaround());
      if (this.platformType() != InternalPlatformType.GAMETEST) {
         String geyserUdpPort = System.getProperty("geyserUdpPort", "");
         String pluginUdpPort = geyserUdpPort.isEmpty() ? System.getProperty("pluginUdpPort", "") : geyserUdpPort;
         if ("-1".equals(pluginUdpPort)) {
            throw new UnsupportedOperationException("This hosting/service provider does not support applications running on the UDP port");
         } else {
            boolean portPropertyApplied = false;
            boolean udpPortPropertyApplied = false;
            String pluginUdpAddress = System.getProperty("geyserUdpAddress", System.getProperty("pluginUdpAddress", ""));
            if (this.platformType() != PlatformType.STANDALONE) {
               int javaPort = this.bootstrap.getServerPort();
               String serverAddress = this.bootstrap.getServerBindAddress();
               if (!serverAddress.isEmpty() && !"0.0.0.0".equals(serverAddress)) {
                  config.java().address(serverAddress);
               } else {
                  try {
                     config.java().address(InetAddress.getLocalHost().getHostAddress());
                  } catch (UnknownHostException var18) {
                     logger.debug("Unknown host when trying to find localhost.");
                     if (config.debugMode()) {
                        var18.printStackTrace();
                     }

                     config.java().address(InetAddress.getLoopbackAddress().getHostAddress());
                  }
               }

               if (javaPort != -1) {
                  config.java().port(javaPort);
               }

               boolean forceMatchServerPort = "server".equals(pluginUdpPort);
               if ((config.bedrock().cloneRemotePort() || forceMatchServerPort) && javaPort != -1) {
                  config.bedrock().port(javaPort);
                  if (forceMatchServerPort) {
                     if (geyserUdpPort.isEmpty()) {
                        logger.info("Port set from system generic property to match Java server.");
                     } else {
                        logger.info("Port set from system property to match Java server.");
                     }

                     portPropertyApplied = true;
                     udpPortPropertyApplied = true;
                  }
               }

               if ("server".equals(pluginUdpAddress)) {
                  String address = this.bootstrap.getServerBindAddress();
                  if (!address.isEmpty()) {
                     config.bedrock().address(address);
                  }
               } else if (!pluginUdpAddress.isEmpty()) {
                  config.bedrock().address(pluginUdpAddress);
               }

               if (!portPropertyApplied && !pluginUdpPort.isEmpty()) {
                  int port = Integer.parseInt(pluginUdpPort);
                  config.bedrock().port(port);
                  if (geyserUdpPort.isEmpty()) {
                     logger.info("Port set from generic system property: " + port);
                  } else {
                     logger.info("Port set from system property: " + port);
                  }

                  udpPortPropertyApplied = true;
               }

               if (this.platformType() != PlatformType.VIAPROXY) {
                  boolean floodgatePresent = this.bootstrap.testFloodgatePluginPresent();
                  if (config.java().authType() == AuthType.FLOODGATE && !floodgatePresent) {
                     logger.severe(
                        GeyserLocale.getLocaleStringLog("geyser.bootstrap.floodgate.not_installed")
                           + " "
                           + GeyserLocale.getLocaleStringLog("geyser.bootstrap.floodgate.disabling")
                     );
                     return;
                  }

                  if (floodgatePresent) {
                     logger.debug("Auto-setting to Floodgate authentication.");
                     config.java().authType(AuthType.FLOODGATE);
                  }
               }
            }

            String transportProperty = System.getProperty("geyserTransport", "");
            if (!transportProperty.isEmpty()) {
               try {
                  GeyserConfig.BedrockConfig.Transport transport = GeyserConfig.BedrockConfig.Transport.valueOf(transportProperty.toUpperCase(Locale.ROOT));
                  config.bedrock().transport(transport);
                  logger.info("Transport set from system property: " + transport.name().toLowerCase(Locale.ROOT));
               } catch (IllegalArgumentException var17) {
                  logger.error(
                     "Invalid transport from system property: "
                        + transportProperty
                        + "! Use \"nethernet\", \"both\" or \"raknet\". Defaulting to configured transport."
                  );
               }
            }

            String signalingModeProperty = System.getProperty("geyserSignalingMode", "");
            if (!signalingModeProperty.isEmpty()) {
               try {
                  GeyserConfig.SignalingConfig.Mode mode = GeyserConfig.SignalingConfig.Mode.valueOf(signalingModeProperty.toUpperCase(Locale.ROOT));
                  config.bedrock().signaling().mode(mode);
                  logger.info("Signaling mode set from system property: " + mode.name().toLowerCase(Locale.ROOT));
               } catch (IllegalArgumentException var16) {
                  logger.error(
                     "Invalid signaling mode from system property: "
                        + signalingModeProperty
                        + "! Use \"builtin\", \"hybrid\", \"nxs\" or \"none\". Defaulting to configured signaling mode."
                  );
               }
            }

            int webrtcPort = portProperty("geyserWebrtcPort", "NetherNet (WebRTC)", logger);
            if (webrtcPort != 0) {
               config.bedrock().webrtcPort(webrtcPort);
               logger.info("NetherNet (WebRTC) port set from system property: " + webrtcPort);
            } else if (udpPortPropertyApplied && config.bedrock().transport() == GeyserConfig.BedrockConfig.Transport.NETHERNET) {
               config.bedrock().webrtcPort(0);
               logger.info("NetherNet (WebRTC) port set from the Bedrock port system property: " + config.bedrock().port());
            }

            int broadcastPort = portProperty("geyserBroadcastPort", "Broadcast", logger);
            if (broadcastPort != 0) {
               config.advanced().bedrock().broadcastPort(broadcastPort);
               logger.info("Broadcast port set from system property: " + broadcastPort);
            }

            config.bedrock().raknetPort(portProperty("geyserRaknetPort", "RakNet", logger));
            config.bedrock().signaling().port(portProperty("geyserSignalingPort", "Built-in signaling", logger));
            if (config.advanced().bedrock().broadcastPort() == 0) {
               config.advanced().bedrock().broadcastPort(config.bedrock().port());
            }

            if (config.bedrock().raknetPort() == 0) {
               config.bedrock().raknetPort(config.bedrock().port());
            }

            if (config.bedrock().signaling().port() == 0) {
               config.bedrock().signaling().port(config.bedrock().port());
            }

            if (!(config instanceof GeyserPluginConfig)) {
               String remoteAddress = config.java().address();
               if (!IP_REGEX.matcher(remoteAddress).matches() && !remoteAddress.equalsIgnoreCase("localhost")) {
                  String[] record = WebUtils.findSrvRecord(this, remoteAddress);
                  if (record != null) {
                     int remotePort = Integer.parseInt(record[2]);
                     config.java().address(remoteAddress = record[3]);
                     config.java().port(remotePort);
                     logger.debug("Found SRV record \"" + remoteAddress + ":" + remotePort + "\"");
                  }
               }
            } else if (!config.advanced().java().useDirectConnection()) {
               logger.warning(
                  "The use-direct-connection config option is deprecated. Please reach out to us on Discord if there's a reason it needs to be disabled."
               );
            }

            this.newsHandler = new NewsHandler("master", this.buildNumber());
            if (Epoll.isAvailable()) {
               this.erosionUnixListener = new UnixSocketClientListener();
            } else {
               logger.debug("Epoll is not available; Erosion's Unix socket handling will not work.");
            }

            GeyserConfig.BedrockConfig.Transport transport = config.bedrock().transport();
            this.geyserServer = null;
            this.netherNetServer = null;
            if (transport.raknet()) {
               this.startRaknet(config, logger);
            }

            if (transport.nethernet()) {
               this.netherNetServer = new NetherNetServer(this);
               this.netherNetServer.start();
            }

            if (config.java().authType() == AuthType.FLOODGATE) {
               try {
                  Key key = new AesKeyProducer().produceFrom(this.bootstrap.getFloodgateKeyPath());
                  this.cipher = new AesCipher(new Base64Topping());
                  this.cipher.init(key);
                  logger.debug("Loaded Floodgate key!");
                  if (config.advanced().bedrock().validateBedrockLogin()) {
                     this.skinUploader = new FloodgateSkinUploader(this).start();
                  }
               } catch (Exception var15) {
                  logger.severe(GeyserLocale.getLocaleStringLog("geyser.auth.floodgate.bad_key"), var15);
               }
            }

            this.setupMetrics(config, logger);
            this.loadSavedAuthChains(config, logger);
            this.newsHandler.handleNews(null, NewsItemAction.ON_SERVER_STARTED);
            if (this.isReloading) {
               this.eventBus.fire(new GeyserPostReloadEvent(this.extensionManager, this.eventBus));
            } else {
               this.eventBus.fire(new GeyserPostInitializeEvent(this.extensionManager, this.eventBus));
            }

            if (config.notifyOnNewBedrockUpdate()) {
               VersionCheckUtils.checkForGeyserUpdate(this::getLogger);
            }
         }
      }
   }

   @NonNull
   @Override
   public List<GeyserSession> onlineConnections() {
      return this.sessionManager.getAllSessions();
   }

   @Override
   public int onlineConnectionsCount() {
      return this.sessionManager.size();
   }

   @MonotonicNonNull
   @Override
   public String usernamePrefix() {
      return null;
   }

   @Nullable
   public GeyserSession connectionByUuid(@NonNull UUID uuid) {
      return this.sessionManager.getSessions().get(uuid);
   }

   @Nullable
   public GeyserSession connectionByXuid(@NonNull String xuid) {
      return this.sessionManager.sessionByXuid(xuid);
   }

   @Override
   public boolean isBedrockPlayer(@NonNull UUID uuid) {
      return this.connectionByUuid(uuid) != null;
   }

   @Override
   public boolean sendForm(@NonNull UUID uuid, @NonNull Form form) {
      Objects.requireNonNull(uuid);
      Objects.requireNonNull(form);
      GeyserSession session = this.connectionByUuid(uuid);
      return session == null ? false : session.sendForm(form);
   }

   @Override
   public boolean sendForm(@NonNull UUID uuid, @NonNull FormBuilder<?, ?, ?> formBuilder) {
      return this.sendForm(uuid, formBuilder.build());
   }

   @Override
   public boolean transfer(@NonNull UUID uuid, @NonNull String address, int port) {
      Objects.requireNonNull(uuid);
      GeyserSession session = this.connectionByUuid(uuid);
      return session == null ? false : session.transfer(address, port);
   }

   private static int portProperty(String property, String description, GeyserLogger logger) {
      String value = System.getProperty(property, "");
      if (value.isEmpty()) {
         return 0;
      } else {
         try {
            int port = Integer.parseInt(value);
            if (port >= 1 && port <= 65535) {
               return port;
            } else {
               throw new NumberFormatException("it must be between 1 and 65535 inclusive");
            }
         } catch (NumberFormatException var5) {
            logger.error("Invalid " + description + " port from system property: " + value + " (" + var5.getMessage() + ")! Defaulting to the configured port.");
            return 0;
         }
      }
   }

   private void startRaknet(GeyserConfig config, GeyserLogger logger) {
      int bedrockThreadCount = Integer.getInteger("Geyser.BedrockNetworkThreads", -1);
      if (bedrockThreadCount == -1) {
         bedrockThreadCount = Math.max(1, SystemPropertyUtil.getInt("io.netty.eventLoopThreads", NettyRuntime.availableProcessors() * 2));
      }

      this.geyserServer = new RaknetServer(this, bedrockThreadCount);
      this.geyserServer.bind(new InetSocketAddress(config.bedrock().address(), config.bedrock().raknetPort())).whenComplete((avoid, throwable) -> {
         String address = config.bedrock().address();
         String port = String.valueOf(config.bedrock().raknetPort());
         if (throwable == null) {
            if ("0.0.0.0".equals(address)) {
               logger.info(GeyserLocale.getLocaleStringLog("geyser.core.start.ip_suppressed", port));
            } else {
               logger.info(GeyserLocale.getLocaleStringLog("geyser.core.start", address, port));
            }
         } else {
            logger.severe(GeyserLocale.getLocaleStringLog("geyser.core.fail", address, port));
            if (!"0.0.0.0".equals(address)) {
               logger.info(Component.text("Suggestion: try setting `address` under `bedrock` in the Geyser config back to 0.0.0.0", NamedTextColor.GREEN));
               logger.info(Component.text("Then, restart this server.", NamedTextColor.GREEN));
            }
         }
      }).join();
   }

   public void disable() {
      this.bootstrap.getGeyserLogger().info(GeyserLocale.getLocaleStringLog("geyser.core.shutdown"));
      if (this.sessionManager.size() >= 1) {
         this.bootstrap.getGeyserLogger().info(GeyserLocale.getLocaleStringLog("geyser.core.shutdown.kick.log", this.sessionManager.size()));
         this.sessionManager.disconnectAll("geyser.core.shutdown.kick.message");
         this.bootstrap.getGeyserLogger().info(GeyserLocale.getLocaleStringLog("geyser.core.shutdown.kick.done"));
      }

      this.runIfNonNull(this.metrics, MetricsBase::shutdown);
      this.runIfNonNull(this.scheduledThread, ExecutorService::shutdown);
      this.runIfNonNull(this.scoreboardUpdater, ScoreboardUpdater::shutdown);
      this.runIfNonNull(this.netherNetServer, NetherNetServer::shutdown);
      this.runIfNonNull(this.geyserServer, RaknetServer::shutdown);
      SkinProvider.shutdown();
      this.runIfNonNull(this.skinUploader, FloodgateSkinUploader::close);
      this.runIfNonNull(this.newsHandler, NewsHandler::shutdown);
      this.runIfNonNull(this.erosionUnixListener, UnixSocketClientListener::close);
      if (this.bootstrap.getGeyserPingPassthrough() instanceof GeyserLegacyPingPassthrough legacyPingPassthrough) {
         legacyPingPassthrough.shutdown();
      }

      ResourcePackLoader.clear();
      if (Registries.WAYPOINT_STYLE_MAPPINGS.loaded()) {
         ((Map)Registries.WAYPOINT_STYLE_MAPPINGS.get()).clear();
      }

      CodeOfConductManager.trySave();
      this.setEnabled(false);
   }

   public void shutdown() {
      this.shuttingDown = true;
      if (this.isEnabled) {
         this.disable();
      }

      this.eventBus.fire(new GeyserShutdownEvent(this.extensionManager, this.eventBus));
      this.extensionManager.disableExtensions();
      this.bootstrap.getGeyserLogger().info(GeyserLocale.getLocaleStringLog("geyser.core.shutdown.done"));
   }

   public void reloadGeyser() {
      this.isReloading = true;
      this.eventBus.fire(new GeyserPreReloadEvent(this.extensionManager, this.eventBus));
      TrustedProxies.invalidate();
      this.bootstrap.onGeyserDisable();
      this.bootstrap.onGeyserEnable();
      this.isReloading = false;
   }

   public boolean isProductionEnvironment() {
      return !"git-local/dev-0000000".equals("git-master-916f0fb") && !"${gitVersion}".equals("git-master-916f0fb");
   }

   @NonNull
   public GeyserExtensionManager extensionManager() {
      return this.extensionManager;
   }

   @NonNull
   public CommandRegistry commandRegistry() {
      return this.bootstrap.getCommandRegistry();
   }

   @NonNull
   @Override
   public <R extends T, T> R provider(@NonNull Class<T> apiClass, Object... args) {
      ProviderSupplier provider = Registries.PROVIDERS.get(apiClass);
      if (provider == null) {
         throw new IllegalArgumentException("No provider found for " + apiClass);
      } else {
         return (R)provider.create(args);
      }
   }

   @NonNull
   public GeyserEventBus eventBus() {
      return this.eventBus;
   }

   @NonNull
   @Override
   public RemoteServer defaultRemoteServer() {
      return this.config().java();
   }

   @NonNull
   @Override
   public BedrockListener bedrockListener() {
      return this.config().bedrock();
   }

   @NonNull
   @Override
   public Path configDirectory() {
      return this.bootstrap.getConfigFolder();
   }

   @NonNull
   @Override
   public Path packDirectory() {
      return this.bootstrap.getConfigFolder().resolve("packs");
   }

   @NonNull
   @Override
   public PlatformType platformType() {
      return this.bootstrap.platformType();
   }

   @NonNull
   @Override
   public MinecraftVersion supportedJavaVersion() {
      return new MinecraftVersionImpl(GameProtocol.getJavaMinecraftVersion(), GameProtocol.getJavaProtocolVersion());
   }

   @NonNull
   @Override
   public List<MinecraftVersion> supportedBedrockVersions() {
      return Collections.unmodifiableList(GameProtocol.SUPPORTED_BEDROCK_VERSIONS);
   }

   @NonNull
   @Override
   public CommandSource consoleCommandSource() {
      return this.getLogger();
   }

   public int buildNumber() {
      return !this.isProductionEnvironment() ? 0 : Integer.parseInt("-1");
   }

   public static GeyserImpl load(GeyserBootstrap bootstrap) {
      return instance == null ? new GeyserImpl(bootstrap) : instance;
   }

   public static void start() {
      if (instance == null) {
         throw new RuntimeException("Geyser has not been loaded yet!");
      } else {
         if (getInstance().isReloading()) {
            instance.startInstance();
         } else {
            instance.initialize();
         }

         instance.setEnabled(true);
      }
   }

   public GeyserLogger getLogger() {
      return this.bootstrap.getGeyserLogger();
   }

   public GeyserConfig config() {
      return this.bootstrap.config();
   }

   public WorldManager getWorldManager() {
      return this.bootstrap.getWorldManager();
   }

   @Nullable
   public String authChainFor(@NonNull String bedrockName) {
      return this.savedAuthChains.get(bedrockName);
   }

   public void saveAuthChain(@NonNull String bedrockName, @NonNull String authChain) {
      if (this.config().savedUserLogins().contains(bedrockName)) {
         if (!Objects.equals(authChain, this.savedAuthChains.put(bedrockName, authChain))) {
            this.scheduleAuthChainsWrite();
         }
      }
   }

   private <T> void runIfNonNull(T nullable, Consumer<T> consumer) {
      if (nullable != null) {
         consumer.accept(nullable);
      }
   }

   private void scheduleAuthChainsWrite() {
      this.scheduledThread.execute(() -> {
         File savedAuthChains = this.getBootstrap().getSavedUserLoginsFolder().resolve("saved-auth-chains.json").toFile();
         Type type = (new TypeToken<Map<String, String>>() {
         }).getType();

         try (FileWriter writer = new FileWriter(savedAuthChains)) {
            GSON.toJson(this.savedAuthChains, type, writer);
         } catch (IOException var8) {
            this.getLogger().error("Unable to write saved refresh tokens!", var8);
         }
      });
   }

   private void setupMetrics(GeyserConfig config, GeyserLogger logger) {
      MetricsPlatform metricsPlatform = this.bootstrap.createMetricsPlatform();
      if (metricsPlatform != null && metricsPlatform.enabled()) {
         this.metrics = new MetricsBase(
            "server-implementation",
            metricsPlatform.serverUuid(),
            5273,
            true,
            builder -> {
               String osName = System.getProperty("os.name");
               String osArch = System.getProperty("os.arch");
               String osVersion = System.getProperty("os.version");
               int coreCount = Runtime.getRuntime().availableProcessors();
               builder.appendField("osName", osName);
               builder.appendField("osArch", osArch);
               builder.appendField("osVersion", osVersion);
               builder.appendField("coreCount", coreCount);
            },
            builder -> {
            },
            null,
            () -> true,
            logger::error,
            logger::info,
            metricsPlatform.logFailedRequests(),
            metricsPlatform.logSentData(),
            metricsPlatform.logResponseStatusText(),
            metricsPlatform.disableRelocateCheck()
         );
         this.metrics.addCustomChart(new SingleLineChart("players", this.sessionManager::size));
         this.metrics.addCustomChart(new SimplePie("authMode", () -> config.java().authType().toString().toLowerCase(Locale.ROOT)));
         Map<String, Map<String, Integer>> platformTypeMap = new HashMap<>();
         Map<String, Integer> serverPlatform = new HashMap<>();
         serverPlatform.put(this.bootstrap.getServerPlatform(), 1);
         platformTypeMap.put(this.platformType().platformName(), serverPlatform);
         this.metrics.addCustomChart(new DrilldownPie("platform", () -> platformTypeMap));
         this.metrics.addCustomChart(new SimplePie("defaultLocale", GeyserLocale::getDefaultLocale));
         this.metrics.addCustomChart(new SimplePie("version", () -> "2.11.3-SNAPSHOT (git-master-916f0fb)"));
         this.metrics.addCustomChart(new SimplePie("javaHaProxyProtocol", () -> String.valueOf(config.advanced().java().useHaproxyProtocol())));
         this.metrics.addCustomChart(new SimplePie("bedrockHaProxyProtocol", () -> String.valueOf(config.advanced().bedrock().useHaproxyProtocol())));
         this.metrics.addCustomChart(new AdvancedPie("playerPlatform", () -> {
            Map<String, Integer> valueMap = new HashMap<>();

            for (GeyserSession session : this.sessionManager.getAllSessions()) {
               if (session != null && session.getClientData() != null) {
                  String os = session.getClientData().getDeviceOs().toString();
                  if (!valueMap.containsKey(os)) {
                     valueMap.put(os, 1);
                  } else {
                     valueMap.put(os, valueMap.get(os) + 1);
                  }
               }
            }

            return valueMap;
         }));
         this.metrics.addCustomChart(new AdvancedPie("playerVersion", () -> {
            Map<String, Integer> valueMap = new HashMap<>();

            for (GeyserSession session : this.sessionManager.getAllSessions()) {
               if (session != null && session.getClientData() != null) {
                  String version = session.getClientData().getGameVersion();
                  if (!valueMap.containsKey(version)) {
                     valueMap.put(version, 1);
                  } else {
                     valueMap.put(version, valueMap.get(version) + 1);
                  }
               }
            }

            return valueMap;
         }));
         String minecraftVersion = this.bootstrap.getMinecraftServerVersion();
         if (minecraftVersion != null) {
            Map<String, Map<String, Integer>> versionMap = new HashMap<>();
            Map<String, Integer> platformMap = new HashMap<>();
            platformMap.put(this.bootstrap.getServerPlatform(), 1);
            versionMap.put(minecraftVersion, platformMap);
            this.metrics.addCustomChart(new DrilldownPie("minecraftServerVersion", () -> versionMap));
         }

         this.metrics.addCustomChart(new DrilldownPie("javaVersion", () -> {
            Map<String, Map<String, Integer>> map = new HashMap<>();
            String javaVersion = System.getProperty("java.version");
            Map<String, Integer> entry = new HashMap<>();
            entry.put(javaVersion, 1);
            String majorVersion = javaVersion.split("\\.")[0];
            int indexOf = javaVersion.lastIndexOf(46);
            String release;
            if (majorVersion.equals("1")) {
               release = "Java " + javaVersion.substring(0, indexOf);
            } else {
               Matcher versionMatcher = Pattern.compile("\\d+").matcher(majorVersion);
               if (versionMatcher.find()) {
                  majorVersion = versionMatcher.group(0);
               }

               release = "Java " + majorVersion;
            }

            map.put(release, entry);
            return map;
         }));
      } else {
         this.metrics = null;
      }
   }

   private void loadSavedAuthChains(GeyserConfig config, GeyserLogger logger) {
      if (config.java().authType() == AuthType.ONLINE) {
         this.savedAuthChains = new ConcurrentHashMap<>();
         Type type = (new TypeToken<Map<String, String>>() {
         }).getType();
         File authChainsFile = this.bootstrap.getSavedUserLoginsFolder().resolve("saved-auth-chains.json").toFile();
         if (authChainsFile.exists()) {
            Map<String, String> authChainFile = null;

            try (FileReader reader = new FileReader(authChainsFile)) {
               authChainFile = (Map<String, String>)GSON.fromJson(reader, type);
            } catch (IOException var13) {
               logger.error("Cannot load saved user tokens!", var13);
            }

            if (authChainFile != null) {
               List<String> validUsers = config.savedUserLogins();
               boolean doWrite = false;

               for (Entry<String, String> entry : authChainFile.entrySet()) {
                  String user = entry.getKey();
                  if (!validUsers.contains(user)) {
                     doWrite = true;
                  } else {
                     this.savedAuthChains.put(user, entry.getValue());
                  }
               }

               if (doWrite) {
                  this.scheduleAuthChainsWrite();
               }
            }
         }
      } else {
         this.savedAuthChains = null;
      }
   }

   @Generated
   public SessionManager getSessionManager() {
      return this.sessionManager;
   }

   @Generated
   public FloodgateCipher getCipher() {
      return this.cipher;
   }

   @Generated
   @Nullable
   public FloodgateSkinUploader getSkinUploader() {
      return this.skinUploader;
   }

   @Generated
   public NewsHandler getNewsHandler() {
      return this.newsHandler;
   }

   @Generated
   public UnixSocketClientListener getErosionUnixListener() {
      return this.erosionUnixListener;
   }

   @Generated
   public boolean isShuttingDown() {
      return this.shuttingDown;
   }

   @Generated
   public ScheduledExecutorService getScheduledThread() {
      return this.scheduledThread;
   }

   @Generated
   public ScoreboardUpdater getScoreboardUpdater() {
      return this.scoreboardUpdater;
   }

   @Generated
   public RaknetServer getGeyserServer() {
      return this.geyserServer;
   }

   @Generated
   public NetherNetServer getNetherNetServer() {
      return this.netherNetServer;
   }

   @Generated
   public GeyserBootstrap getBootstrap() {
      return this.bootstrap;
   }

   @Generated
   public GeyserEventBus getEventBus() {
      return this.eventBus;
   }

   @Generated
   public GeyserExtensionManager getExtensionManager() {
      return this.extensionManager;
   }

   @Generated
   public MetricsBase getMetrics() {
      return this.metrics;
   }

   @Generated
   public PendingMicrosoftAuthentication getPendingMicrosoftAuthentication() {
      return this.pendingMicrosoftAuthentication;
   }

   @Generated
   public boolean isReloading() {
      return this.isReloading;
   }

   @Generated
   public boolean isEnabled() {
      return this.isEnabled;
   }

   @Generated
   public void setShuttingDown(final boolean shuttingDown) {
      this.shuttingDown = shuttingDown;
   }

   @Generated
   public static GeyserImpl getInstance() {
      return instance;
   }

   @Generated
   public void setReloading(final boolean isReloading) {
      this.isReloading = isReloading;
   }

   @Generated
   public void setEnabled(final boolean isEnabled) {
      this.isEnabled = isEnabled;
   }
}
