package org.geysermc.geyser.configuration;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.geysermc.geyser.api.network.AuthType;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultBoolean;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultNumeric;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultString;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.range.NumericRange;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta.Comment;
import org.geysermc.geyser.text.AsteriskSerializer;
import org.geysermc.geyser.util.CooldownUtils;

@ConfigSerializable
final class GeyserPluginConfigImpl implements GeyserPluginConfig {
   @Comment("Network settings for the Bedrock listener")
   private GeyserConfig.BedrockConfig bedrock = new GeyserPluginConfigImpl.BedrockConfigImpl();
   @Comment("Network settings for the Java server connection")
   private GeyserPluginConfig.IntegratedJavaConfig java = new GeyserPluginConfigImpl.IntegratedJavaConfigImpl();
   @Comment("MOTD settings")
   private GeyserPluginConfig.PluginMotdConfig motd = new GeyserPluginConfigImpl.PluginMotdConfigImpl();
   @Comment("Gameplay options that affect Bedrock players")
   private GeyserConfig.GameplayConfig gameplay = new GeyserPluginConfigImpl.GameplayConfigImpl();
   @DefaultString("system")
   @Comment("The default locale if we don't have the one the client requested. If set to \"system\", the system's language will be used.")
   private String defaultLocale = "system";
   @DefaultBoolean(true)
   @Comment("Whether player IP addresses will be logged by the server.")
   private boolean logPlayerIpAddresses = true;
   @Comment("For online mode authentication type only.\nStores a list of Bedrock player usernames that should have their Java Edition account saved after login.\nThis saves a token that can be reused to authenticate the player later. This does not save emails or passwords,\nbut you should still be cautious when adding to this list and giving others access to this Geyser instance's files.\nRemoving a name from this list will delete its cached login information on the next Geyser startup.\nThe file that tokens will be saved in is in the same folder as this config, named \"saved-refresh-tokens.json\".")
   private List<String> savedUserLogins = GeyserPluginConfig.super.savedUserLogins();
   @DefaultNumeric(120L)
   @Comment("For online mode authentication type only.\nSpecify how many seconds to wait while user authorizes Geyser to access their Microsoft account.\nUser is allowed to disconnect from the server during this period.")
   private int pendingAuthenticationTimeout = 120;
   @DefaultBoolean(true)
   @Comment("Whether to alert the console and operators that a new Geyser version is available that supports a Bedrock version\nthat this Geyser version does not support. It's recommended to keep this option enabled, as many Bedrock platforms\nauto-update.")
   private boolean notifyOnNewBedrockUpdate = true;
   @Comment("Advanced configuration options. These usually do not need modifications.")
   private GeyserConfig.AdvancedConfig advanced = new GeyserPluginConfigImpl.AdvancedConfigImpl();
   @DefaultBoolean(true)
   @Comment("bStats is a stat tracker that is entirely anonymous and tracks only basic information\nabout Geyser, such as how many people are online, how many servers are using Geyser,\nwhat OS is being used, etc. You can learn more about bStats here: https://bstats.org/.\nhttps://bstats.org/plugin/server-implementation/GeyserMC")
   @ExcludePlatform(
      platforms = {"BungeeCord", "Spigot", "Velocity"}
   )
   private boolean enableMetrics = true;
   @Comment("The bstats metrics uuid. Do not touch!")
   @ExcludePlatform(
      platforms = {"BungeeCord", "Spigot", "Velocity"}
   )
   private UUID metricsUuid = GeyserPluginConfig.super.metricsUuid();
   @Comment("If debug messages should be sent through console")
   private boolean debugMode;
   @Comment("Do not change!")
   private int configVersion = GeyserPluginConfig.super.configVersion();

   @Override
   public GeyserPluginConfig.IntegratedJavaConfig java() {
      return this.java;
   }

   @Override
   public GeyserPluginConfig.PluginMotdConfig motd() {
      return this.motd;
   }

   @Override
   public GeyserConfig.BedrockConfig bedrock() {
      return this.bedrock;
   }

   @Override
   public GeyserConfig.GameplayConfig gameplay() {
      return this.gameplay;
   }

   @Override
   public String defaultLocale() {
      return this.defaultLocale;
   }

   @Override
   public boolean logPlayerIpAddresses() {
      return this.logPlayerIpAddresses;
   }

   @Override
   public List<String> savedUserLogins() {
      return this.savedUserLogins;
   }

   @Override
   public int pendingAuthenticationTimeout() {
      return this.pendingAuthenticationTimeout;
   }

   @Override
   public boolean notifyOnNewBedrockUpdate() {
      return this.notifyOnNewBedrockUpdate;
   }

   @Override
   public GeyserConfig.AdvancedConfig advanced() {
      return this.advanced;
   }

   @Override
   public boolean enableMetrics() {
      return this.enableMetrics;
   }

   @Override
   public UUID metricsUuid() {
      return this.metricsUuid;
   }

   @Override
   public boolean debugMode() {
      return this.debugMode;
   }

   @Override
   public int configVersion() {
      return this.configVersion;
   }

   @ConfigSerializable
   static final class AdvancedBedrockConfigImpl implements GeyserConfig.AdvancedBedrockConfig {
      @DefaultNumeric(0L)
      @Comment("The port to broadcast to Bedrock clients with the MOTD that they should use to connect to the server.\nA value of 0 will broadcast the port specified above.\nDO NOT change this unless Geyser runs on a different port than the one that is used to connect.")
      @NumericRange(
         from = 0L,
         to = 65535L
      )
      private int broadcastPort = 0;
      @DefaultNumeric(6L)
      @Comment("How much to compress network traffic to the Bedrock client. The higher the number, the more CPU usage used, but\nthe smaller the bandwidth used. Does not have any effect below -1 or above 9. Set to -1 to disable.")
      @NumericRange(
         from = -1L,
         to = 9L
      )
      private int compressionLevel = 6;
      @DefaultBoolean(false)
      @Comment("Whether to expect HAPROXY protocol for connecting Bedrock clients.\nThis is useful only when you are running a reverse proxy in front of your Geyser instance.\nThis applies to RakNet and to built-in signaling. Signaling connections without a PROXY header are still accepted.\nIF YOU DON'T KNOW WHAT THIS IS, DON'T TOUCH IT!")
      private boolean useHaproxyProtocol = false;
      @Comment("A list of allowed HAPROXY protocol speaking proxy IP addresses/subnets. Only effective when \"use-haproxy-protocol\" is enabled, and\nshould really only be used when you are not able to use a proper firewall (usually true with shared hosting providers etc.).\nBuilt-in signaling also only trusts forwarded player addresses from these proxies.\nKeeping this list empty means there is no IP address whitelist.\nIP addresses, subnets, and links to plain text files are supported.")
      private List<String> haproxyProtocolWhitelistedIps = GeyserConfig.AdvancedBedrockConfig.super.haproxyProtocolWhitelistedIps();
      @DefaultBoolean(false)
      @Comment("Should be enabled if this Geyser instance is behind a WaterdogPE proxy. If enabled, Geyser will\nuse the xuid / address sent from WaterdogPE and reject clients that do not send it.\n")
      private boolean useWaterdogpeForwarding = false;
      @DefaultNumeric(1400L)
      @Comment("The internet supports a maximum MTU of 1492 but could cause issues with packet fragmentation.\n1400 is the default.")
      private int mtu = 1400;
      @DefaultBoolean(true)
      @Comment("This option disables the auth step Geyser performs for connecting Bedrock players.\nIt can be used to allow connections from ProxyPass and WaterdogPE. In these cases, make sure that users\ncannot directly connect to this Geyser instance. See https://www.spigotmc.org/wiki/firewall-guide/ for\nassistance - and use UDP instead of TCP.\nDisabling Bedrock authentication for other use-cases is NOT SUPPORTED, as it allows anyone to spoof usernames, and is therefore a security risk.\nAll Floodgate functionality (including skin uploading and account linking) will also not work when this option is disabled.")
      private boolean validateBedrockLogin = true;

      @Override
      public int broadcastPort() {
         return this.broadcastPort;
      }

      @Override
      public void broadcastPort(int port) {
         this.broadcastPort = port;
      }

      @Override
      public int compressionLevel() {
         return this.compressionLevel;
      }

      @Override
      public boolean useHaproxyProtocol() {
         return this.useHaproxyProtocol;
      }

      @Override
      public List<String> haproxyProtocolWhitelistedIps() {
         return this.haproxyProtocolWhitelistedIps;
      }

      @Override
      public boolean useWaterdogpeForwarding() {
         return this.useWaterdogpeForwarding;
      }

      @Override
      public int mtu() {
         return this.mtu;
      }

      @Override
      public boolean validateBedrockLogin() {
         return this.validateBedrockLogin;
      }
   }

   @ConfigSerializable
   static final class AdvancedConfigImpl implements GeyserConfig.AdvancedConfig {
      @Comment("Specify how many days player skin images will be cached to disk to save downloading them from the internet.\nA value of 0 is disabled. (Default: 0)")
      private int cacheImages;
      @DefaultNumeric(20L)
      @Comment("Geyser updates the Scoreboard after every Scoreboard packet, but when Geyser tries to handle\na lot of scoreboard packets per second, this can cause serious lag.\nThis option allows you to specify after how many Scoreboard packets per seconds\nthe Scoreboard updates will be limited to four updates per second.")
      private int scoreboardPacketThreshold = 20;
      @DefaultBoolean(true)
      @Comment("Whether Geyser should send team names in command suggestions.\nDisable this if you have a lot of teams used that you don't need as suggestions.")
      private boolean addTeamSuggestions = true;
      @Comment("A list of remote resource pack urls to send to the Bedrock client for downloading.\nThe Bedrock client is very picky about how these are delivered - please see our wiki page for further info: https://geysermc.org/wiki/geyser/packs/\n")
      private List<String> resourcePackUrls = GeyserConfig.AdvancedConfig.super.resourcePackUrls();
      @DefaultString("key.pem")
      @Comment("Floodgate uses encryption to ensure use from authorized sources.\nThis should point to the public key generated by Floodgate (BungeeCord, Spigot or Velocity)\nYou can ignore this when not using Floodgate.\nIf you're using a plugin version of Floodgate on the same server, the key will automatically be picked up from Floodgate.")
      private String floodgateKeyFile = "key.pem";
      @Comment("Advanced networking options for the Geyser to Java server connection")
      private GeyserConfig.AdvancedJavaConfig java = new GeyserConfigImpl.AdvancedJavaConfigImpl();
      @Comment("Advanced networking options for Geyser's Bedrock listener")
      private GeyserConfig.AdvancedBedrockConfig bedrock = new GeyserConfigImpl.AdvancedBedrockConfigImpl();

      @Override
      public int cacheImages() {
         return this.cacheImages;
      }

      @Override
      public int scoreboardPacketThreshold() {
         return this.scoreboardPacketThreshold;
      }

      @Override
      public boolean addTeamSuggestions() {
         return this.addTeamSuggestions;
      }

      @Override
      public List<String> resourcePackUrls() {
         return this.resourcePackUrls;
      }

      @Override
      public String floodgateKeyFile() {
         return this.floodgateKeyFile;
      }

      @Override
      public GeyserConfig.AdvancedJavaConfig java() {
         return this.java;
      }

      @Override
      public GeyserConfig.AdvancedBedrockConfig bedrock() {
         return this.bedrock;
      }
   }

   @ConfigSerializable
   static final class AdvancedJavaConfigImpl implements GeyserConfig.AdvancedJavaConfig {
      @Comment("Whether to enable HAPROXY protocol when connecting to the Java server.\nThis is useful only when:\n1) Your Java server supports HAPROXY protocol (it probably doesn't)\n2) You run Velocity or BungeeCord with the option enabled in the proxy's main config.\nIF YOU DON'T KNOW WHAT THIS IS, DON'T TOUCH IT!")
      private boolean useHaproxyProtocol;
      @DefaultString("")
      @Comment("Selects which BungeeCord listener Geyser should connect to, based on the listener's bind address and port.\nThis config option must only be set when there are more than one listeners configured in the BungeeCord config.\nExample: \"0.0.0.0:25577\"\n")
      @IncludePlatform(
         platforms = {"BungeeCord"}
      )
      private String bungeeListener = "";
      @DefaultBoolean(true)
      @Comment("Whether to connect directly into the Java server without creating a TCP connection.\nThis should only be disabled if a plugin that interfaces with packets or the network does not work correctly with Geyser.\nIf enabled, the remote address and port sections are ignored.\nIf disabled, expect performance decrease and latency increase.\n")
      @PluginSpecific
      private boolean useDirectConnection = true;
      @DefaultBoolean(true)
      @Comment("Whether Geyser should attempt to disable packet compression (from the Java Server to Geyser) for Bedrock players.\nThis should be a benefit as there is no need to compress data when Java packets aren't being handled over the network.\nThis requires use-direct-connection to be true.\n")
      @PluginSpecific
      private boolean disableCompression = true;

      @Override
      public boolean useHaproxyProtocol() {
         return this.useHaproxyProtocol;
      }

      @Override
      public String bungeeListener() {
         return this.bungeeListener;
      }

      @Override
      public boolean useDirectConnection() {
         return this.useDirectConnection;
      }

      @Override
      public boolean disableCompression() {
         return this.disableCompression;
      }
   }

   @ConfigSerializable
   static final class BedrockConfigImpl implements GeyserConfig.BedrockConfig {
      @DefaultString("0.0.0.0")
      @Comment("The IP address that Geyser will bind on to listen for incoming Bedrock connections.\nGenerally, you should only change this if you want to limit what IPs can connect to your server.")
      @AsteriskSerializer.Asterisk
      private String address = "0.0.0.0";
      @DefaultNumeric(19132L)
      @Comment("The port that Geyser will listen on for incoming Bedrock connections.\nBuilt-in signaling uses this port over TCP, and RakNet uses it over UDP.")
      @NumericRange(
         from = 0L,
         to = 65535L
      )
      private int port = 19132;
      @DefaultNumeric(0L)
      @Comment("The UDP port that NetherNet connections use. 0 means the same port as above.\nIf raknet and nethernet transport mode are used in parallel, then this port has to be different to the port above.")
      @NumericRange(
         from = 0L,
         to = 65535L
      )
      private int webrtcPort = 0;
      private transient int raknetPort;
      @Comment("How Bedrock players connect. Changes require a restart.\n\"nethernet\" uses NetherNet (with signaling), which is the new connection method for Bedrock Edition.\n\"both\" accepts both NetherNet and RakNet. They each need their own UDP port: see \"webrtc-port\".\n\"raknet\" only accepts RakNet, the now deprecated connection method which will be removed in the future.")
      private GeyserConfig.BedrockConfig.Transport transport = GeyserConfig.BedrockConfig.super.transport();
      @DefaultBoolean(false)
      @Comment("Some hosting services change your Java port everytime you start the server and require the same port to be used for Bedrock.\nThis option makes the Bedrock port the same as the Java port every time you start the server.")
      @PluginSpecific
      private boolean cloneRemotePort = false;
      @Comment("Signaling is how Bedrock players find this server and start a NetherNet connection to it.\nOnly used with the \"nethernet\" and \"both\" transports. Changes require a restart.")
      private GeyserConfig.SignalingConfig signaling = new GeyserConfigImpl.SignalingConfigImpl();

      @Override
      public String address() {
         return this.address;
      }

      @Override
      public void address(String address) {
         this.address = address;
      }

      @Override
      public int port() {
         return this.port;
      }

      @Override
      public void port(int port) {
         this.port = port;
      }

      @Override
      public int webrtcPort() {
         return this.webrtcPort;
      }

      @Override
      public void webrtcPort(int port) {
         this.webrtcPort = port;
      }

      @Override
      public int raknetPort() {
         return this.raknetPort;
      }

      @Override
      public void raknetPort(int port) {
         this.raknetPort = port;
      }

      @Override
      public GeyserConfig.BedrockConfig.Transport transport() {
         return this.transport;
      }

      @Override
      public void transport(GeyserConfig.BedrockConfig.Transport transport) {
         this.transport = transport;
      }

      @Override
      public boolean cloneRemotePort() {
         return this.cloneRemotePort;
      }

      @Override
      public GeyserConfig.SignalingConfig signaling() {
         return this.signaling;
      }
   }

   @ConfigSerializable
   static final class GameplayConfigImpl implements GeyserConfig.GameplayConfig {
      @DefaultString("Geyser")
      @Comment("The server name that will be sent to Minecraft: Bedrock Edition clients. This is visible in both the pause menu and the settings menu.")
      private String serverName = "Geyser";
      @Comment("Allow a fake cooldown indicator to be sent. Bedrock players otherwise do not see a cooldown as they still use 1.8 combat.\nPlease note: with the integrated pack disabled, some users may see a black box during the cooldown sequence, like below:\nhttps://geysermc.org/img/external/cooldown_indicator.png\nThis can be resolved by enabling the integrated pack, or by going into Bedrock settings under the accessibility tab and setting \"Text Background Opacity\" to 0.\nThis setting can be set to \"crosshair\", \"hotbar\", or \"disabled\"")
      private CooldownUtils.CooldownType cooldownType = GeyserConfig.GameplayConfig.super.cooldownType();
      @DefaultBoolean(true)
      @Comment("Bedrock clients can freeze when opening up the command prompt for the first time if given a lot of commands.\nDisabling this will prevent command suggestions from being sent and solve freezing for Bedrock clients.")
      private boolean commandSuggestions = true;
      @DefaultBoolean(true)
      @Comment("Показывать Bedrock-игрокам подкоманды команд плагинов (например, /bair give, /bair reload).\nПодкоманды берутся из автодополнения самих плагинов. Работает только на Spigot/Paper.")
      private boolean subcommandSuggestions = true;
      @DefaultBoolean(true)
      @Comment("Controls if coordinates are shown to players.")
      private boolean showCoordinates = true;
      @Comment("Whether Bedrock players are blocked from performing their scaffolding-style bridging.")
      private boolean disableBedrockScaffolding;
      @Comment("Bedrock prevents building and displaying blocks above Y127 in the Nether.\nThis config option works around that by changing the Nether dimension ID to the End ID.\nThe main downside to this is that the entire Nether will have the same red fog rather than having different fog for each biome.")
      private boolean netherRoofWorkaround;
      @DefaultBoolean(true)
      @Comment("Whether to show Bedrock Edition emotes to other Bedrock Edition players.\n")
      private boolean emotesEnabled = true;
      @DefaultBoolean(true)
      @Comment("Whether to remove legacy text formatting codes sent by Bedrock players.\nUnlike on Java Edition, typing section signs for legacy color codes is possible on Bedrock Edition.\nSee https://minecraft.wiki/w/Formatting_codes for further information.\n")
      private boolean blockLegacyCodes = true;
      @DefaultString("minecraft:barrier")
      @Comment("Which item to use to mark unavailable slots in a Bedrock player inventory. Examples of this are the 2x2 crafting grid while in creative,\nor custom inventory menus with sizes different from the usual 3x9. A barrier block is the default item.\nThis config option can be set to any Bedrock item identifier. If you want to set this to a custom item, make sure that you specify the item in the following format: \"geyser_custom:<mapping-name>\"\n")
      private String unusableSpaceBlock = "minecraft:barrier";
      @DefaultBoolean(true)
      @Comment("Whether to add any items and blocks which normally does not exist in Bedrock Edition.\nThis should only need to be disabled if using a proxy that does not use the \"transfer packet\" style of server switching.\nIf this is disabled, furnace minecart items will be mapped to hopper minecart items.\nGeyser's block, item, and skull mappings systems will also be disabled.\nThis option requires a restart of Geyser in order to change its setting.")
      private boolean enableCustomContent = true;
      @DefaultBoolean(true)
      @Comment("Force clients to load all resource packs if there are any.\nIf set to false, it allows the user to connect to the server even if they don't\nwant to download the resource packs.")
      private boolean forceResourcePacks = true;
      @DefaultBoolean(true)
      @Comment("Whether to automatically serve a resource pack that is required for some Geyser features to all connecting Bedrock players.\nIf enabled, force-resource-packs will be enabled.")
      private boolean enableIntegratedPack = true;
      @Comment("Whether to forward player ping to the server. While enabling this will allow Bedrock players to have more accurate\nping, it may also cause players to time out more easily.")
      private boolean forwardPlayerPing;
      @Comment("Allows Xbox achievements to be unlocked.\nIf a player types in an unknown command, they will receive a message that states cheats are disabled.\nOtherwise, commands work as expected.")
      private boolean xboxAchievementsEnabled;
      @DefaultNumeric(128L)
      @Comment("The maximum number of custom skulls to be displayed per player. Increasing this may decrease performance on weaker devices.\nA value of 0 will disable all custom skulls.\nSetting this to -1 will cause all custom skulls to be displayed regardless of distance or number.")
      private int maxVisibleCustomSkulls = 128;
      @DefaultNumeric(32L)
      @Comment("The radius in blocks around the player in which custom skulls are displayed.")
      private int customSkullRenderDistance = 32;

      @Override
      public String serverName() {
         return this.serverName;
      }

      @Override
      public CooldownUtils.CooldownType cooldownType() {
         return this.cooldownType;
      }

      @Override
      public boolean commandSuggestions() {
         return this.commandSuggestions;
      }

      @Override
      public boolean subcommandSuggestions() {
         return this.subcommandSuggestions;
      }

      @Override
      public boolean showCoordinates() {
         return this.showCoordinates;
      }

      @Override
      public boolean disableBedrockScaffolding() {
         return this.disableBedrockScaffolding;
      }

      @Override
      public boolean netherRoofWorkaround() {
         return this.netherRoofWorkaround;
      }

      @Override
      public boolean emotesEnabled() {
         return this.emotesEnabled;
      }

      @Override
      public boolean blockLegacyCodes() {
         return this.blockLegacyCodes;
      }

      @Override
      public String unusableSpaceBlock() {
         return this.unusableSpaceBlock;
      }

      @Override
      public boolean enableCustomContent() {
         return this.enableCustomContent;
      }

      @Override
      public boolean forceResourcePacks() {
         return this.forceResourcePacks;
      }

      @Override
      public boolean enableIntegratedPack() {
         return this.enableIntegratedPack;
      }

      @Override
      public boolean forwardPlayerPing() {
         return this.forwardPlayerPing;
      }

      @Override
      public boolean xboxAchievementsEnabled() {
         return this.xboxAchievementsEnabled;
      }

      @Override
      public int maxVisibleCustomSkulls() {
         return this.maxVisibleCustomSkulls;
      }

      @Override
      public int customSkullRenderDistance() {
         return this.customSkullRenderDistance;
      }
   }

   @ConfigSerializable
   static final class IntegratedJavaConfigImpl implements GeyserPluginConfig.IntegratedJavaConfig {
      private transient String address;
      private transient int port;
      @Comment("What type of authentication Bedrock players will be checked against when logging into the Java server.\nCan be \"floodgate\" (see https://wiki.geysermc.org/floodgate/), \"online\", or \"offline\".")
      private AuthType authType = GeyserPluginConfig.IntegratedJavaConfig.super.authType();

      @Override
      public String address() {
         return this.address;
      }

      @Override
      public void address(String address) {
         this.address = address;
      }

      @Override
      public int port() {
         return this.port;
      }

      @Override
      public void port(int port) {
         this.port = port;
      }

      @Override
      public AuthType authType() {
         return this.authType;
      }

      @Override
      public void authType(AuthType authType) {
         this.authType = authType;
      }
   }

   @ConfigSerializable
   static final class JavaConfigImpl implements GeyserConfig.JavaConfig {
      private String address;
      private int port;
      @Comment("What type of authentication Bedrock players will be checked against when logging into the Java server.\nCan be \"floodgate\" (see https://wiki.geysermc.org/floodgate/), \"online\", or \"offline\".")
      private AuthType authType = GeyserConfig.JavaConfig.super.authType();
      private boolean forwardHostname;

      @Override
      public void address(String address) {
         this.address = address;
      }

      @Override
      public void port(int port) {
         this.port = port;
      }

      @Override
      public AuthType authType() {
         return this.authType;
      }

      @Override
      public void authType(AuthType authType) {
         this.authType = authType;
      }

      @Override
      public boolean forwardHostname() {
         return this.forwardHostname;
      }

      @Override
      public String address() {
         return this.address;
      }

      @Override
      public int port() {
         return this.port;
      }
   }

   @ConfigSerializable
   static final class MotdConfigImpl implements GeyserConfig.MotdConfig {
      @DefaultString("Geyser")
      @Comment("The MOTD that will be broadcasted to Minecraft: Bedrock Edition clients. This is irrelevant if \"passthrough-motd\" is set to true.\nIf either of these are empty, the respective string will default to \"Geyser\"")
      private String primaryMotd = "Geyser";
      @DefaultString("Another Geyser server.")
      private String secondaryMotd = "Another Geyser server.";
      @DefaultBoolean(true)
      @Comment("Whether Geyser should relay the MOTD from the Java server to Bedrock players.")
      private boolean passthroughMotd = true;
      @DefaultNumeric(100L)
      @Comment("Maximum amount of players that can connect.\nThis is only visual, and is only applied if passthrough-motd is disabled.")
      private int maxPlayers = 100;
      @DefaultBoolean(true)
      @Comment("Whether to relay the player count and max players from the Java server to Bedrock players.")
      private boolean passthroughPlayerCounts = true;
      @DefaultBoolean(true)
      @Comment("Whether to use server API methods to determine the Java server's MOTD and ping passthrough.\nThere is no need to disable this unless your MOTD or player count does not appear properly.")
      @PluginSpecific
      private boolean integratedPingPassthrough = true;
      @DefaultNumeric(3L)
      @Comment("How often to ping the Java server to refresh MOTD and player count, in seconds.")
      private int pingPassthroughInterval = 3;

      @Override
      public String primaryMotd() {
         return this.primaryMotd;
      }

      @Override
      public String secondaryMotd() {
         return this.secondaryMotd;
      }

      @Override
      public boolean passthroughMotd() {
         return this.passthroughMotd;
      }

      @Override
      public int maxPlayers() {
         return this.maxPlayers;
      }

      @Override
      public boolean passthroughPlayerCounts() {
         return this.passthroughPlayerCounts;
      }

      @Override
      public boolean integratedPingPassthrough() {
         return this.integratedPingPassthrough;
      }

      @Override
      public int pingPassthroughInterval() {
         return this.pingPassthroughInterval;
      }
   }

   @ConfigSerializable
   static final class PluginMotdConfigImpl implements GeyserPluginConfig.PluginMotdConfig {
      @DefaultString("Geyser")
      @Comment("The MOTD that will be broadcasted to Minecraft: Bedrock Edition clients. This is irrelevant if \"passthrough-motd\" is set to true.\nIf either of these are empty, the respective string will default to \"Geyser\"")
      private String primaryMotd = "Geyser";
      @DefaultString("Another Geyser server.")
      private String secondaryMotd = "Another Geyser server.";
      @DefaultBoolean(true)
      @Comment("Whether Geyser should relay the MOTD from the Java server to Bedrock players.")
      private boolean passthroughMotd = true;
      @DefaultNumeric(100L)
      @Comment("Maximum amount of players that can connect.\nThis is only visual, and is only applied if passthrough-motd is disabled.")
      private int maxPlayers = 100;
      @DefaultBoolean(true)
      @Comment("Whether to relay the player count and max players from the Java server to Bedrock players.")
      private boolean passthroughPlayerCounts = true;
      @DefaultBoolean(true)
      @Comment("Whether to use server API methods to determine the Java server's MOTD and ping passthrough.\nThere is no need to disable this unless your MOTD or player count does not appear properly.")
      @PluginSpecific
      private boolean integratedPingPassthrough = true;
      @Comment("How often to ping the Java server to refresh MOTD and player count, in seconds.\nOnly relevant if integrated-ping-passthrough is disabled.")
      @DefaultNumeric(3L)
      private int pingPassthroughInterval = 3;

      @Override
      public int pingPassthroughInterval() {
         return this.pingPassthroughInterval;
      }

      @Override
      public String primaryMotd() {
         return this.primaryMotd;
      }

      @Override
      public String secondaryMotd() {
         return this.secondaryMotd;
      }

      @Override
      public boolean passthroughMotd() {
         return this.passthroughMotd;
      }

      @Override
      public int maxPlayers() {
         return this.maxPlayers;
      }

      @Override
      public boolean passthroughPlayerCounts() {
         return this.passthroughPlayerCounts;
      }

      @Override
      public boolean integratedPingPassthrough() {
         return this.integratedPingPassthrough;
      }
   }

   @ConfigSerializable
   static final class SignalingConfigImpl implements GeyserConfig.SignalingConfig {
      @Comment("How Bedrock players find this server over NetherNet.\n\"builtin\": Geyser runs a local signaling server on the Bedrock port over TCP. This option is not compatible\nwith running the Java server on the Bedrock port.\n\"nxs\": Geyser registers with the external signaling service configured below.\n\"hybrid\": uses both \"builtin\" and \"nxs\".\n\"none\" turns signaling off.")
      private GeyserConfig.SignalingConfig.Mode mode = GeyserConfig.SignalingConfig.super.mode();
      private transient int port;
      @Comment("Settings for built-in signaling. Only used in the \"builtin\" and \"hybrid\" modes.")
      private GeyserConfig.SignalingConfig.BuiltinConfig builtin = new GeyserConfigImpl.SignalingConfigImpl.BuiltinConfigImpl();
      @Comment("Settings for the external signaling service. Only used in the \"nxs\" and \"hybrid\" modes, or when built-in signaling cannot run.")
      private GeyserConfig.SignalingConfig.NxsConfig nxs = new GeyserConfigImpl.SignalingConfigImpl.NxsConfigImpl();

      @Override
      public GeyserConfig.SignalingConfig.Mode mode() {
         return this.mode;
      }

      @Override
      public void mode(GeyserConfig.SignalingConfig.Mode mode) {
         this.mode = mode;
      }

      @Override
      public int port() {
         return this.port;
      }

      @Override
      public void port(int port) {
         this.port = port;
      }

      @Override
      public GeyserConfig.SignalingConfig.BuiltinConfig builtin() {
         return this.builtin;
      }

      @Override
      public GeyserConfig.SignalingConfig.NxsConfig nxs() {
         return this.nxs;
      }

      @ConfigSerializable
      static final class BuiltinConfigImpl implements GeyserConfig.SignalingConfig.BuiltinConfig {
         @Comment("Serves signaling over HTTPS as well as HTTP, on the same port.")
         private GeyserConfig.SignalingConfig.BuiltinConfig.HttpsConfig https = new GeyserConfigImpl.SignalingConfigImpl.BuiltinConfigImpl.HttpsConfigImpl();

         @Override
         public GeyserConfig.SignalingConfig.BuiltinConfig.HttpsConfig https() {
            return this.https;
         }

         @ConfigSerializable
         static final class HttpsConfigImpl implements GeyserConfig.SignalingConfig.BuiltinConfig.HttpsConfig {
            @DefaultString("")
            @Comment("Path to a TLS certificate: either a PEM chain (with its key in \"private-key\"), or a PKCS12 file\n(leave \"private-key\" empty). Players reaching signaling over TLS are not shown the \"trust on first use\" prompt.\nLeave this empty to only serve plain HTTP.")
            private String certificate = "";
            @DefaultString("")
            @Comment("PEM private key for \"certificate\". Leave empty when that is a PKCS12 file.")
            private String privateKey = "";
            @DefaultString("")
            @Comment("Password for the PKCS12 file, or for the PEM key if it is encrypted.\nUse \"file:/path/to/password\" to read it from a file instead, which is safer than writing it here.")
            @AsteriskSerializer.Secret
            private String password = "";

            @Override
            public String certificate() {
               return this.certificate;
            }

            @Override
            public String privateKey() {
               return this.privateKey;
            }

            @Override
            public String password() {
               return this.password;
            }
         }
      }

      @ConfigSerializable
      static final class NxsConfigImpl implements GeyserConfig.SignalingConfig.NxsConfig {
         @Comment("Additional public UDP endpoints players can reach this server on, e.g. 198.51.100.1:19133 or [2001:db8::1]:19133. Port forwarding is not set up for you.")
         private List<String> advertiseAddresses = GeyserConfig.SignalingConfig.NxsConfig.super.advertiseAddresses();
         @DefaultString("")
         @Comment("Access token for the signaling service, or file:/path/to/token to read it from a file. Leave empty to register without an account.")
         @AsteriskSerializer.Secret
         private String token = "";
         @DefaultString("https://agent.warden.cloud")
         @Comment("Address of the external signaling service (NXS). Defaults to warden.")
         private String endpoint = "https://agent.warden.cloud";
         @Comment("Additional details sent to the signaling service, such as \"region\" or \"pool\" to choose where this server is listed.\nOther keys are sent as registration tags.")
         private Map<String, String> data = GeyserConfig.SignalingConfig.NxsConfig.super.data();

         @Override
         public List<String> advertiseAddresses() {
            return this.advertiseAddresses;
         }

         @Override
         public String token() {
            return this.token;
         }

         @Override
         public String endpoint() {
            return this.endpoint;
         }

         @Override
         public Map<String, String> data() {
            return this.data;
         }
      }
   }
}
