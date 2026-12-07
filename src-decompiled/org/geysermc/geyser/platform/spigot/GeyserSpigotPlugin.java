package org.geysermc.geyser.platform.spigot;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.data.MappingData;
import com.viaversion.viaversion.api.protocol.ProtocolPathEntry;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import io.netty.buffer.ByteBuf;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.event.server.ServerLoadEvent.LoadType;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.FloodgateKeyLoader;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.adapters.paper.PaperAdapters;
import org.geysermc.geyser.adapters.spigot.SpigotAdapters;
import org.geysermc.geyser.api.event.lifecycle.GeyserRegisterPermissionsEvent;
import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.command.CommandRegistry;
import org.geysermc.geyser.command.CommandSourceConverter;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.command.SubcommandProvider;
import org.geysermc.geyser.configuration.GeyserPluginConfig;
import org.geysermc.geyser.dump.BootstrapDumpInfo;
import org.geysermc.geyser.level.WorldManager;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.ping.GeyserLegacyPingPassthrough;
import org.geysermc.geyser.ping.IGeyserPingPassthrough;
import org.geysermc.geyser.platform.spigot.command.SpigotCommandRegistry;
import org.geysermc.geyser.platform.spigot.command.SpigotCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.BukkitCommandManager;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.execution.ExecutionCoordinator;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.paper.LegacyPaperCommandManager;
import org.geysermc.geyser.platform.spigot.world.GeyserPistonListener;
import org.geysermc.geyser.platform.spigot.world.GeyserSpigotBlockPlaceListener;
import org.geysermc.geyser.platform.spigot.world.manager.GeyserSpigotLegacyNativeWorldManager;
import org.geysermc.geyser.platform.spigot.world.manager.GeyserSpigotNativeWorldManager;
import org.geysermc.geyser.platform.spigot.world.manager.GeyserSpigotWorldManager;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.util.metrics.MetricsPlatform;

public class GeyserSpigotPlugin extends JavaPlugin implements GeyserBootstrap {
   private CommandRegistry commandRegistry;
   private GeyserPluginConfig geyserConfig;
   private GeyserSpigotInjector geyserInjector;
   private final GeyserSpigotLogger geyserLogger = (GeyserSpigotLogger)(GeyserPaperLogger.supported()
      ? new GeyserPaperLogger(this, this.getLogger())
      : new GeyserSpigotLogger(this.getLogger()));
   private IGeyserPingPassthrough geyserSpigotPingPassthrough;
   private GeyserSpigotWorldManager geyserWorldManager;
   private GeyserImpl geyser;
   private GeyserSpigotSubcommandProvider subcommandProvider;
   private String minecraftVersion;

   public void onLoad() {
      this.onGeyserInitialize();
   }

   @Override
   public void onGeyserInitialize() {
      GeyserLocale.init(this);

      try {
         ByteBuf.class.getMethod("writeShortLE", int.class);
         Class.forName("org.bukkit.event.server.ServerLoadEvent");
         BlockData.class.getMethod("getAsString");
      } catch (NoSuchMethodException | ClassNotFoundException var4) {
         this.geyserLogger.error("*********************************************");
         this.geyserLogger.error("");
         this.geyserLogger.error(GeyserLocale.getLocaleStringLog("geyser.bootstrap.unsupported_server.header"));
         this.geyserLogger.error(GeyserLocale.getLocaleStringLog("geyser.bootstrap.unsupported_server.message", "1.13.2"));
         this.geyserLogger.error("");
         this.geyserLogger.error("*********************************************");
         return;
      }

      try {
         Class.forName("net.md_5.bungee.chat.ComponentSerializer");
      } catch (ClassNotFoundException var5) {
         if (!PaperAdventure.canSendMessageUsingComponent()) {
            this.geyserLogger.error("*********************************************");
            this.geyserLogger.error("");
            this.geyserLogger.error(GeyserLocale.getLocaleStringLog("geyser.bootstrap.unsupported_server_type.header", this.getServer().getName()));
            this.geyserLogger.error(GeyserLocale.getLocaleStringLog("geyser.bootstrap.unsupported_server_type.message", "Paper"));
            this.geyserLogger.error("");
            this.geyserLogger.error("*********************************************");
            return;
         }
      }

      try {
         Class.forName("io.netty.util.internal.ObjectPool$ObjectCreator");
      } catch (ClassNotFoundException var3) {
         this.geyserLogger.error("*********************************************");
         this.geyserLogger.error("");
         this.geyserLogger.error("This version of Spigot is using an outdated version of netty. Please use Paper instead!");
         this.geyserLogger.error("");
         this.geyserLogger.error("*********************************************");
         return;
      }

      try {
         if (Bukkit.getServer().spigot().getConfig().getBoolean("settings.bungeecord")) {
            this.warnInvalidProxySetups("BungeeCord");
            return;
         }

         if (Bukkit.getServer().spigot().getPaperConfig().getBoolean("proxies.velocity.enabled")) {
            this.warnInvalidProxySetups("Velocity");
            return;
         }
      } catch (NoSuchMethodError var2) {
      }

      this.geyserConfig = this.loadConfig(GeyserPluginConfig.class);
      if (this.geyserConfig != null) {
         this.minecraftVersion = Bukkit.getServer().getVersion().split("\\(MC: ")[1].split("\\)")[0];
         this.geyser = GeyserImpl.load(this);
      }
   }

   public void onEnable() {
      if (this.geyser == null) {
         Bukkit.getPluginManager().disablePlugin(this);
      } else {
         CommandSourceConverter<CommandSender> sourceConverter = new CommandSourceConverter<>(
            CommandSender.class, Bukkit::getPlayer, Bukkit::getConsoleSender, SpigotCommandSource::new
         );

         LegacyPaperCommandManager<GeyserCommandSource> cloud;
         try {
            cloud = new LegacyPaperCommandManager<>(this, ExecutionCoordinator.simpleCoordinator(), sourceConverter);
         } catch (Exception var5) {
            throw new RuntimeException(var5);
         }

         try {
            cloud.registerBrigadier();
         } catch (BukkitCommandManager.BrigadierInitializationException var4) {
            this.geyserLogger.debug("Failed to initialize Brigadier support: " + var4.getMessage());
         }

         this.commandRegistry = new SpigotCommandRegistry(this.geyser, cloud);
         Bukkit.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onServerLoaded(ServerLoadEvent event) {
               if (event.getType() == LoadType.RELOAD) {
                  GeyserSpigotPlugin.this.geyser.setShuttingDown(false);
               }

               GeyserSpigotPlugin.this.onGeyserEnable();
            }
         }, this);
      }
   }

   @Override
   public void onGeyserEnable() {
      if (GeyserImpl.getInstance().isReloading()) {
         this.geyserConfig = this.loadConfig(GeyserPluginConfig.class);
         if (this.geyserConfig == null) {
            Bukkit.getPluginManager().disablePlugin(this);
            return;
         }
      }

      GeyserImpl.start();
      if (!this.geyserConfig.motd().integratedPingPassthrough()) {
         this.geyserSpigotPingPassthrough = GeyserLegacyPingPassthrough.init(this.geyser);
      } else if (ReflectedNames.checkPaperPingEvent()) {
         this.geyserSpigotPingPassthrough = new GeyserPaperPingPassthrough(this.geyserLogger);
      } else if (ReflectedNames.newSpigotPingConstructorExists()) {
         this.geyserSpigotPingPassthrough = new GeyserSpigotPingPassthrough(this.geyserLogger);
      } else {
         this.geyserSpigotPingPassthrough = GeyserLegacyPingPassthrough.init(this.geyser);
      }

      this.geyserLogger
         .debug("Spigot ping passthrough type: " + (this.geyserSpigotPingPassthrough == null ? null : this.geyserSpigotPingPassthrough.getClass()));
      if (!GeyserImpl.getInstance().isReloading()) {
         boolean isViaVersion = Bukkit.getPluginManager().getPlugin("ViaVersion") != null;
         GeyserSpigotVersionChecker.checkForSupportedProtocol(this.geyserLogger, isViaVersion);
         this.geyserInjector = new GeyserSpigotInjector(isViaVersion);
         this.geyserInjector.initializeLocalChannel(this);
         if (Boolean.parseBoolean(System.getProperty("Geyser.UseDirectAdapters", "true"))) {
            try {
               boolean isPaper = false;

               try {
                  String name = Bukkit.getServer().getClass().getPackage().getName();
                  String nmsVersion = name.substring(name.lastIndexOf(46) + 1);
                  SpigotAdapters.registerWorldAdapter(nmsVersion);
                  this.geyserLogger.debug("Using spigot NMS adapter for nms version: " + nmsVersion);
               } catch (Exception var5) {
                  this.geyserLogger.debug("Unable to find spigot world manager: " + var5.getMessage());
                  int protocolVersion = Bukkit.getUnsafe().getProtocolVersion();
                  PaperAdapters.registerClosestWorldAdapter(protocolVersion);
                  isPaper = true;
                  this.geyserLogger.debug("Using paper world adapter for protocol version: " + protocolVersion);
               }

               if (isViaVersion && this.isViaVersionNeeded()) {
                  this.geyserWorldManager = new GeyserSpigotLegacyNativeWorldManager(this, isPaper);
               } else {
                  this.geyserWorldManager = new GeyserSpigotNativeWorldManager(this, isPaper);
               }

               this.geyserLogger.debug("Using world manager of type: " + this.geyserWorldManager.getClass().getSimpleName());
            } catch (Throwable var6) {
               if (this.geyserConfig.debugMode()) {
                  this.geyserLogger.debug("Error while attempting to find NMS adapter. Most likely, this can be safely ignored. :)");
                  var6.printStackTrace();
               }
            }
         } else {
            this.geyserLogger.debug("Not using NMS adapter as it is disabled via system property.");
         }

         if (this.geyserWorldManager == null) {
            this.geyserWorldManager = new GeyserSpigotWorldManager(this);
            this.geyserLogger.debug("Using default world manager.");
         }

         PluginManager pluginManager = Bukkit.getPluginManager();
         this.geyser
            .eventBus()
            .fire(
               (GeyserRegisterPermissionsEvent)(permission, def) -> {
                  Objects.requireNonNull(permission, "permission");
                  Objects.requireNonNull(def, "permission default for " + permission);
                  if (!permission.isBlank()) {
                     PermissionDefault permissionDefault = switch (def) {
                        case TRUE -> PermissionDefault.TRUE;
                        case FALSE -> PermissionDefault.FALSE;
                        case NOT_SET -> PermissionDefault.OP;
                     };
                     Permission existingPermission = pluginManager.getPermission(permission);
                     if (existingPermission != null) {
                        this.geyserLogger
                           .debug(
                              "permission " + permission + " with default " + existingPermission.getDefault() + " is being overridden by " + permissionDefault
                           );
                        pluginManager.removePermission(permission);
                     }

                     pluginManager.addPermission(new Permission(permission, permissionDefault));
                  }
               }
            );
         GeyserSpigotBlockPlaceListener blockPlaceListener = new GeyserSpigotBlockPlaceListener(this.geyser, this.geyserWorldManager);
         pluginManager.registerEvents(blockPlaceListener, this);
         pluginManager.registerEvents(new GeyserPistonListener(this.geyser, this.geyserWorldManager), this);
         pluginManager.registerEvents(new GeyserSpigotUpdateListener(), this);
         this.subcommandProvider = new GeyserSpigotSubcommandProvider(this);
         pluginManager.registerEvents(this.subcommandProvider, this);
      }
   }

   @Override
   public void onGeyserDisable() {
      if (this.geyser != null) {
         this.geyser.disable();
      }
   }

   @Override
   public void onGeyserShutdown() {
      if (this.geyser != null) {
         this.geyser.shutdown();
      }

      if (this.geyserInjector != null) {
         this.geyserInjector.shutdown();
      }
   }

   public void onDisable() {
      this.onGeyserShutdown();
   }

   @NonNull
   @Override
   public PlatformType platformType() {
      return PlatformType.SPIGOT;
   }

   public GeyserPluginConfig config() {
      return this.geyserConfig;
   }

   public GeyserSpigotLogger getGeyserLogger() {
      return this.geyserLogger;
   }

   @Override
   public CommandRegistry getCommandRegistry() {
      return this.commandRegistry;
   }

   @Override
   public IGeyserPingPassthrough getGeyserPingPassthrough() {
      return this.geyserSpigotPingPassthrough;
   }

   @Override
   public WorldManager getWorldManager() {
      return this.geyserWorldManager;
   }

   @Override
   public Path getConfigFolder() {
      return this.getDataFolder().toPath();
   }

   @Override
   public BootstrapDumpInfo getDumpInfo() {
      return new GeyserSpigotDumpInfo();
   }

   @Override
   public String getMinecraftServerVersion() {
      return this.minecraftVersion;
   }

   @NonNull
   @Override
   public String getServerPlatform() {
      return Bukkit.getName();
   }

   @Override
   public SocketAddress getSocketAddress() {
      return this.geyserInjector.getServerSocketAddress();
   }

   public ProtocolVersion getServerProtocolVersion() {
      return ProtocolVersion.getClosest(this.minecraftVersion);
   }

   private boolean isViaVersionNeeded() {
      ProtocolVersion serverVersion = this.getServerProtocolVersion();
      List<ProtocolPathEntry> protocolList = Via.getManager()
         .getProtocolManager()
         .getProtocolPath(GameProtocol.getJavaProtocolVersion(), serverVersion.getVersion());
      if (protocolList == null) {
         return false;
      } else {
         for (int i = protocolList.size() - 1; i >= 0; i--) {
            MappingData mappingData = protocolList.get(i).protocol().getMappingData();
            if (mappingData != null) {
               return true;
            }
         }

         return false;
      }
   }

   @NonNull
   @Override
   public String getServerBindAddress() {
      return Bukkit.getIp();
   }

   @Override
   public int getServerPort() {
      return Bukkit.getPort();
   }

   @Override
   public SubcommandProvider getSubcommandProvider() {
      return this.subcommandProvider;
   }

   @Override
   public boolean testFloodgatePluginPresent() {
      return Bukkit.getPluginManager().getPlugin("floodgate") != null;
   }

   @Override
   public Path getFloodgateKeyPath() {
      Plugin floodgate = Bukkit.getPluginManager().getPlugin("floodgate");
      Path geyserDataFolder = this.getDataFolder().toPath();
      Path floodgateDataFolder = floodgate != null ? floodgate.getDataFolder().toPath() : null;
      return FloodgateKeyLoader.getKeyPath(this.geyserConfig, floodgateDataFolder, geyserDataFolder, this.geyserLogger);
   }

   @Override
   public MetricsPlatform createMetricsPlatform() {
      return new SpigotMetrics(this);
   }

   private void warnInvalidProxySetups(String platform) {
      this.geyserLogger.error("*********************************************");
      this.geyserLogger.error("");
      this.geyserLogger.error(GeyserLocale.getLocaleStringLog("geyser.bootstrap.unsupported_proxy_backend", platform));
      this.geyserLogger.error(GeyserLocale.getLocaleStringLog("geyser.bootstrap.setup_guide", "https://geysermc.org/wiki/geyser/setup/"));
      this.geyserLogger.error("");
      this.geyserLogger.error("*********************************************");
   }
}
