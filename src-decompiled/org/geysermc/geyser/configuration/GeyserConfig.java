package org.geysermc.geyser.configuration;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.network.AuthType;
import org.geysermc.geyser.api.network.BedrockListener;
import org.geysermc.geyser.api.network.RemoteServer;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.Field;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultBoolean;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultNumeric;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultString;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.range.NumericRange;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta.Comment;
import org.geysermc.geyser.text.AsteriskSerializer;
import org.geysermc.geyser.util.CooldownUtils;

@ConfigSerializable
public interface GeyserConfig {
   @Comment("Network settings for the Bedrock listener")
   GeyserConfig.BedrockConfig bedrock();

   @Comment("Network settings for the Java server connection")
   GeyserConfig.JavaConfig java();

   @Comment("MOTD settings")
   GeyserConfig.MotdConfig motd();

   @Comment("Gameplay options that affect Bedrock players")
   GeyserConfig.GameplayConfig gameplay();

   @Comment("The default locale if we don't have the one the client requested. If set to \"system\", the system's language will be used.")
   @DefaultString("system")
   @NonNull
   String defaultLocale();

   @Comment("Whether player IP addresses will be logged by the server.")
   @DefaultBoolean(true)
   boolean logPlayerIpAddresses();

   @Comment("For online mode authentication type only.\nStores a list of Bedrock player usernames that should have their Java Edition account saved after login.\nThis saves a token that can be reused to authenticate the player later. This does not save emails or passwords,\nbut you should still be cautious when adding to this list and giving others access to this Geyser instance's files.\nRemoving a name from this list will delete its cached login information on the next Geyser startup.\nThe file that tokens will be saved in is in the same folder as this config, named \"saved-refresh-tokens.json\".")
   default List<String> savedUserLogins() {
      return List.of("ThisExampleUsernameShouldBeLongEnoughToNeverBeAnXboxUsername", "ThisOtherExampleUsernameShouldAlsoBeLongEnough");
   }

   @Comment("For online mode authentication type only.\nSpecify how many seconds to wait while user authorizes Geyser to access their Microsoft account.\nUser is allowed to disconnect from the server during this period.")
   @DefaultNumeric(120L)
   int pendingAuthenticationTimeout();

   @Comment("Whether to alert the console and operators that a new Geyser version is available that supports a Bedrock version\nthat this Geyser version does not support. It's recommended to keep this option enabled, as many Bedrock platforms\nauto-update.")
   @DefaultBoolean(true)
   boolean notifyOnNewBedrockUpdate();

   @Comment("Advanced configuration options. These usually do not need modifications.")
   GeyserConfig.AdvancedConfig advanced();

   @Comment("bStats is a stat tracker that is entirely anonymous and tracks only basic information\nabout Geyser, such as how many people are online, how many servers are using Geyser,\nwhat OS is being used, etc. You can learn more about bStats here: https://bstats.org/.\nhttps://bstats.org/plugin/server-implementation/GeyserMC")
   @DefaultBoolean(true)
   @ExcludePlatform(
      platforms = {"BungeeCord", "Spigot", "Velocity"}
   )
   boolean enableMetrics();

   @Comment("The bstats metrics uuid. Do not touch!")
   @ExcludePlatform(
      platforms = {"BungeeCord", "Spigot", "Velocity"}
   )
   default UUID metricsUuid() {
      return UUID.randomUUID();
   }

   @Comment("If debug messages should be sent through console")
   boolean debugMode();

   @Comment("Do not change!")
   default int configVersion() {
      return 8;
   }

   @ConfigSerializable
   public interface AdvancedBedrockConfig {
      @Comment("The port to broadcast to Bedrock clients with the MOTD that they should use to connect to the server.\nA value of 0 will broadcast the port specified above.\nDO NOT change this unless Geyser runs on a different port than the one that is used to connect.")
      @DefaultNumeric(0L)
      @NumericRange(
         from = 0L,
         to = 65535L
      )
      int broadcastPort();

      void broadcastPort(int port);

      @Comment("How much to compress network traffic to the Bedrock client. The higher the number, the more CPU usage used, but\nthe smaller the bandwidth used. Does not have any effect below -1 or above 9. Set to -1 to disable.")
      @DefaultNumeric(6L)
      @NumericRange(
         from = -1L,
         to = 9L
      )
      int compressionLevel();

      @Comment("Whether to expect HAPROXY protocol for connecting Bedrock clients.\nThis is useful only when you are running a reverse proxy in front of your Geyser instance.\nThis applies to RakNet and to built-in signaling. Signaling connections without a PROXY header are still accepted.\nIF YOU DON'T KNOW WHAT THIS IS, DON'T TOUCH IT!")
      @DefaultBoolean
      boolean useHaproxyProtocol();

      @Comment("A list of allowed HAPROXY protocol speaking proxy IP addresses/subnets. Only effective when \"use-haproxy-protocol\" is enabled, and\nshould really only be used when you are not able to use a proper firewall (usually true with shared hosting providers etc.).\nBuilt-in signaling also only trusts forwarded player addresses from these proxies.\nKeeping this list empty means there is no IP address whitelist.\nIP addresses, subnets, and links to plain text files are supported.")
      default List<String> haproxyProtocolWhitelistedIps() {
         return Collections.emptyList();
      }

      @Comment("Should be enabled if this Geyser instance is behind a WaterdogPE proxy. If enabled, Geyser will\nuse the xuid / address sent from WaterdogPE and reject clients that do not send it.\n")
      @DefaultBoolean
      boolean useWaterdogpeForwarding();

      @Comment("The internet supports a maximum MTU of 1492 but could cause issues with packet fragmentation.\n1400 is the default.")
      @DefaultNumeric(1400L)
      int mtu();

      @Comment("This option disables the auth step Geyser performs for connecting Bedrock players.\nIt can be used to allow connections from ProxyPass and WaterdogPE. In these cases, make sure that users\ncannot directly connect to this Geyser instance. See https://www.spigotmc.org/wiki/firewall-guide/ for\nassistance - and use UDP instead of TCP.\nDisabling Bedrock authentication for other use-cases is NOT SUPPORTED, as it allows anyone to spoof usernames, and is therefore a security risk.\nAll Floodgate functionality (including skin uploading and account linking) will also not work when this option is disabled.")
      @DefaultBoolean(true)
      boolean validateBedrockLogin();
   }

   @ConfigSerializable
   public interface AdvancedConfig {
      @Comment("Specify how many days player skin images will be cached to disk to save downloading them from the internet.\nA value of 0 is disabled. (Default: 0)")
      int cacheImages();

      @Comment("Geyser updates the Scoreboard after every Scoreboard packet, but when Geyser tries to handle\na lot of scoreboard packets per second, this can cause serious lag.\nThis option allows you to specify after how many Scoreboard packets per seconds\nthe Scoreboard updates will be limited to four updates per second.")
      @DefaultNumeric(20L)
      int scoreboardPacketThreshold();

      @Comment("Whether Geyser should send team names in command suggestions.\nDisable this if you have a lot of teams used that you don't need as suggestions.")
      @DefaultBoolean(true)
      boolean addTeamSuggestions();

      @Comment("A list of remote resource pack urls to send to the Bedrock client for downloading.\nThe Bedrock client is very picky about how these are delivered - please see our wiki page for further info: https://geysermc.org/wiki/geyser/packs/\n")
      default List<String> resourcePackUrls() {
         return Collections.emptyList();
      }

      @Comment("Floodgate uses encryption to ensure use from authorized sources.\nThis should point to the public key generated by Floodgate (BungeeCord, Spigot or Velocity)\nYou can ignore this when not using Floodgate.\nIf you're using a plugin version of Floodgate on the same server, the key will automatically be picked up from Floodgate.")
      @DefaultString("key.pem")
      String floodgateKeyFile();

      @Comment("Advanced networking options for the Geyser to Java server connection")
      GeyserConfig.AdvancedJavaConfig java();

      @Comment("Advanced networking options for Geyser's Bedrock listener")
      GeyserConfig.AdvancedBedrockConfig bedrock();
   }

   @ConfigSerializable
   public interface AdvancedJavaConfig {
      @Comment("Whether to enable HAPROXY protocol when connecting to the Java server.\nThis is useful only when:\n1) Your Java server supports HAPROXY protocol (it probably doesn't)\n2) You run Velocity or BungeeCord with the option enabled in the proxy's main config.\nIF YOU DON'T KNOW WHAT THIS IS, DON'T TOUCH IT!")
      boolean useHaproxyProtocol();

      @Comment("Selects which BungeeCord listener Geyser should connect to, based on the listener's bind address and port.\nThis config option must only be set when there are more than one listeners configured in the BungeeCord config.\nExample: \"0.0.0.0:25577\"\n")
      @DefaultString
      @IncludePlatform(
         platforms = {"BungeeCord"}
      )
      String bungeeListener();

      @Comment("Whether to connect directly into the Java server without creating a TCP connection.\nThis should only be disabled if a plugin that interfaces with packets or the network does not work correctly with Geyser.\nIf enabled, the remote address and port sections are ignored.\nIf disabled, expect performance decrease and latency increase.\n")
      @DefaultBoolean(true)
      @PluginSpecific
      boolean useDirectConnection();

      @Comment("Whether Geyser should attempt to disable packet compression (from the Java Server to Geyser) for Bedrock players.\nThis should be a benefit as there is no need to compress data when Java packets aren't being handled over the network.\nThis requires use-direct-connection to be true.\n")
      @DefaultBoolean(true)
      @PluginSpecific
      boolean disableCompression();
   }

   @ConfigSerializable
   public interface BedrockConfig extends BedrockListener {
      @Comment("The IP address that Geyser will bind on to listen for incoming Bedrock connections.\nGenerally, you should only change this if you want to limit what IPs can connect to your server.")
      @DefaultString("0.0.0.0")
      @AsteriskSerializer.Asterisk
      @NonNull
      @Override
      String address();

      void address(String address);

      @Comment("The port that Geyser will listen on for incoming Bedrock connections.\nBuilt-in signaling uses this port over TCP, and RakNet uses it over UDP.")
      @DefaultNumeric(19132L)
      @NumericRange(
         from = 0L,
         to = 65535L
      )
      @Override
      int port();

      void port(int port);

      @Comment("The UDP port that NetherNet connections use. 0 means the same port as above.\nIf raknet and nethernet transport mode are used in parallel, then this port has to be different to the port above.")
      @DefaultNumeric(0L)
      @NumericRange(
         from = 0L,
         to = 65535L
      )
      int webrtcPort();

      void webrtcPort(int port);

      @Field
      int raknetPort();

      void raknetPort(int port);

      @Comment("How Bedrock players connect. Changes require a restart.\n\"nethernet\" uses NetherNet (with signaling), which is the new connection method for Bedrock Edition.\n\"both\" accepts both NetherNet and RakNet. They each need their own UDP port: see \"webrtc-port\".\n\"raknet\" only accepts RakNet, the now deprecated connection method which will be removed in the future.")
      default GeyserConfig.BedrockConfig.Transport transport() {
         return GeyserConfig.BedrockConfig.Transport.RAKNET;
      }

      void transport(GeyserConfig.BedrockConfig.Transport transport);

      @Comment("Some hosting services change your Java port everytime you start the server and require the same port to be used for Bedrock.\nThis option makes the Bedrock port the same as the Java port every time you start the server.")
      @DefaultBoolean
      @PluginSpecific
      boolean cloneRemotePort();

      @Comment("Signaling is how Bedrock players find this server and start a NetherNet connection to it.\nOnly used with the \"nethernet\" and \"both\" transports. Changes require a restart.")
      GeyserConfig.SignalingConfig signaling();

      @Override
      default int broadcastPort() {
         return GeyserImpl.getInstance().config().advanced().bedrock().broadcastPort();
      }

      @Override
      default String primaryMotd() {
         return GeyserImpl.getInstance().config().motd().primaryMotd();
      }

      @Override
      default String secondaryMotd() {
         return GeyserImpl.getInstance().config().motd().secondaryMotd();
      }

      @Override
      default String serverName() {
         return GeyserImpl.getInstance().config().gameplay().serverName();
      }

      public static enum Transport {
         NETHERNET,
         BOTH,
         RAKNET;

         public boolean raknet() {
            return this == BOTH || this == RAKNET;
         }

         public boolean nethernet() {
            return this == BOTH || this == NETHERNET;
         }
      }
   }

   @ConfigSerializable
   public interface GameplayConfig {
      @Comment("The server name that will be sent to Minecraft: Bedrock Edition clients. This is visible in both the pause menu and the settings menu.")
      @DefaultString("Geyser")
      String serverName();

      @Comment("Allow a fake cooldown indicator to be sent. Bedrock players otherwise do not see a cooldown as they still use 1.8 combat.\nPlease note: with the integrated pack disabled, some users may see a black box during the cooldown sequence, like below:\nhttps://geysermc.org/img/external/cooldown_indicator.png\nThis can be resolved by enabling the integrated pack, or by going into Bedrock settings under the accessibility tab and setting \"Text Background Opacity\" to 0.\nThis setting can be set to \"crosshair\", \"hotbar\", or \"disabled\"")
      default CooldownUtils.CooldownType cooldownType() {
         return CooldownUtils.CooldownType.CROSSHAIR;
      }

      @Comment("Bedrock clients can freeze when opening up the command prompt for the first time if given a lot of commands.\nDisabling this will prevent command suggestions from being sent and solve freezing for Bedrock clients.")
      @DefaultBoolean(true)
      boolean commandSuggestions();

      @Comment("Показывать Bedrock-игрокам подкоманды команд плагинов (например, /bair give, /bair reload).\nПодкоманды берутся из автодополнения самих плагинов. Работает только на Spigot/Paper.")
      @DefaultBoolean(true)
      boolean subcommandSuggestions();

      @Comment("Controls if coordinates are shown to players.")
      @DefaultBoolean(true)
      boolean showCoordinates();

      @Comment("Whether Bedrock players are blocked from performing their scaffolding-style bridging.")
      boolean disableBedrockScaffolding();

      @Comment("Bedrock prevents building and displaying blocks above Y127 in the Nether.\nThis config option works around that by changing the Nether dimension ID to the End ID.\nThe main downside to this is that the entire Nether will have the same red fog rather than having different fog for each biome.")
      boolean netherRoofWorkaround();

      @Comment("Whether to show Bedrock Edition emotes to other Bedrock Edition players.\n")
      @DefaultBoolean(true)
      boolean emotesEnabled();

      @Comment("Whether to remove legacy text formatting codes sent by Bedrock players.\nUnlike on Java Edition, typing section signs for legacy color codes is possible on Bedrock Edition.\nSee https://minecraft.wiki/w/Formatting_codes for further information.\n")
      @DefaultBoolean(true)
      boolean blockLegacyCodes();

      @Comment("Which item to use to mark unavailable slots in a Bedrock player inventory. Examples of this are the 2x2 crafting grid while in creative,\nor custom inventory menus with sizes different from the usual 3x9. A barrier block is the default item.\nThis config option can be set to any Bedrock item identifier. If you want to set this to a custom item, make sure that you specify the item in the following format: \"geyser_custom:<mapping-name>\"\n")
      @DefaultString("minecraft:barrier")
      String unusableSpaceBlock();

      @Comment("Whether to add any items and blocks which normally does not exist in Bedrock Edition.\nThis should only need to be disabled if using a proxy that does not use the \"transfer packet\" style of server switching.\nIf this is disabled, furnace minecart items will be mapped to hopper minecart items.\nGeyser's block, item, and skull mappings systems will also be disabled.\nThis option requires a restart of Geyser in order to change its setting.")
      @DefaultBoolean(true)
      boolean enableCustomContent();

      @Comment("Force clients to load all resource packs if there are any.\nIf set to false, it allows the user to connect to the server even if they don't\nwant to download the resource packs.")
      @DefaultBoolean(true)
      boolean forceResourcePacks();

      @Comment("Whether to automatically serve a resource pack that is required for some Geyser features to all connecting Bedrock players.\nIf enabled, force-resource-packs will be enabled.")
      @DefaultBoolean(true)
      boolean enableIntegratedPack();

      @Comment("Whether to forward player ping to the server. While enabling this will allow Bedrock players to have more accurate\nping, it may also cause players to time out more easily.")
      boolean forwardPlayerPing();

      @Comment("Allows Xbox achievements to be unlocked.\nIf a player types in an unknown command, they will receive a message that states cheats are disabled.\nOtherwise, commands work as expected.")
      boolean xboxAchievementsEnabled();

      @Comment("The maximum number of custom skulls to be displayed per player. Increasing this may decrease performance on weaker devices.\nA value of 0 will disable all custom skulls.\nSetting this to -1 will cause all custom skulls to be displayed regardless of distance or number.")
      @DefaultNumeric(128L)
      int maxVisibleCustomSkulls();

      @Comment("The radius in blocks around the player in which custom skulls are displayed.")
      @DefaultNumeric(32L)
      int customSkullRenderDistance();
   }

   @ConfigSerializable
   public interface JavaConfig extends RemoteServer {
      void address(String address);

      void port(int port);

      @Comment("What type of authentication Bedrock players will be checked against when logging into the Java server.\nCan be \"floodgate\" (see https://wiki.geysermc.org/floodgate/), \"online\", or \"offline\".")
      @NonNull
      @Override
      default AuthType authType() {
         return AuthType.ONLINE;
      }

      void authType(AuthType authType);

      boolean forwardHostname();

      @Override
      default String minecraftVersion() {
         return GameProtocol.getJavaMinecraftVersion();
      }

      @Override
      default int protocolVersion() {
         return GameProtocol.getJavaProtocolVersion();
      }

      @Override
      default boolean resolveSrv() {
         return false;
      }
   }

   @ConfigSerializable
   public interface MotdConfig {
      @Comment("The MOTD that will be broadcasted to Minecraft: Bedrock Edition clients. This is irrelevant if \"passthrough-motd\" is set to true.\nIf either of these are empty, the respective string will default to \"Geyser\"")
      @DefaultString("Geyser")
      String primaryMotd();

      @DefaultString("Another Geyser server.")
      String secondaryMotd();

      @Comment("Whether Geyser should relay the MOTD from the Java server to Bedrock players.")
      @DefaultBoolean(true)
      boolean passthroughMotd();

      @Comment("Maximum amount of players that can connect.\nThis is only visual, and is only applied if passthrough-motd is disabled.")
      @DefaultNumeric(100L)
      int maxPlayers();

      @Comment("Whether to relay the player count and max players from the Java server to Bedrock players.")
      @DefaultBoolean(true)
      boolean passthroughPlayerCounts();

      @Comment("Whether to use server API methods to determine the Java server's MOTD and ping passthrough.\nThere is no need to disable this unless your MOTD or player count does not appear properly.")
      @DefaultBoolean(true)
      @PluginSpecific
      boolean integratedPingPassthrough();

      @Comment("How often to ping the Java server to refresh MOTD and player count, in seconds.")
      @DefaultNumeric(3L)
      int pingPassthroughInterval();
   }

   @ConfigSerializable
   public interface SignalingConfig {
      @Comment("How Bedrock players find this server over NetherNet.\n\"builtin\": Geyser runs a local signaling server on the Bedrock port over TCP. This option is not compatible\nwith running the Java server on the Bedrock port.\n\"nxs\": Geyser registers with the external signaling service configured below.\n\"hybrid\": uses both \"builtin\" and \"nxs\".\n\"none\" turns signaling off.")
      default GeyserConfig.SignalingConfig.Mode mode() {
         return GeyserConfig.SignalingConfig.Mode.BUILTIN;
      }

      void mode(GeyserConfig.SignalingConfig.Mode mode);

      @Field
      int port();

      void port(int port);

      @Comment("Settings for built-in signaling. Only used in the \"builtin\" and \"hybrid\" modes.")
      GeyserConfig.SignalingConfig.BuiltinConfig builtin();

      @Comment("Settings for the external signaling service. Only used in the \"nxs\" and \"hybrid\" modes, or when built-in signaling cannot run.")
      GeyserConfig.SignalingConfig.NxsConfig nxs();

      @ConfigSerializable
      public interface BuiltinConfig {
         @Comment("Serves signaling over HTTPS as well as HTTP, on the same port.")
         GeyserConfig.SignalingConfig.BuiltinConfig.HttpsConfig https();

         @ConfigSerializable
         public interface HttpsConfig {
            @Comment("Path to a TLS certificate: either a PEM chain (with its key in \"private-key\"), or a PKCS12 file\n(leave \"private-key\" empty). Players reaching signaling over TLS are not shown the \"trust on first use\" prompt.\nLeave this empty to only serve plain HTTP.")
            @DefaultString
            String certificate();

            @Comment("PEM private key for \"certificate\". Leave empty when that is a PKCS12 file.")
            @DefaultString
            String privateKey();

            @Comment("Password for the PKCS12 file, or for the PEM key if it is encrypted.\nUse \"file:/path/to/password\" to read it from a file instead, which is safer than writing it here.")
            @DefaultString
            @AsteriskSerializer.Secret
            String password();
         }
      }

      public static enum Mode {
         BUILTIN,
         NXS,
         HYBRID,
         NONE;

         public boolean builtin() {
            return this == BUILTIN || this == HYBRID;
         }

         public boolean nxs() {
            return this == NXS || this == HYBRID;
         }
      }

      @ConfigSerializable
      public interface NxsConfig {
         @Comment("Additional public UDP endpoints players can reach this server on, e.g. 198.51.100.1:19133 or [2001:db8::1]:19133. Port forwarding is not set up for you.")
         default List<String> advertiseAddresses() {
            return List.of();
         }

         @Comment("Access token for the signaling service, or file:/path/to/token to read it from a file. Leave empty to register without an account.")
         @DefaultString
         @AsteriskSerializer.Secret
         String token();

         @Comment("Address of the external signaling service (NXS). Defaults to warden.")
         @DefaultString("https://agent.warden.cloud")
         String endpoint();

         @Comment("Additional details sent to the signaling service, such as \"region\" or \"pool\" to choose where this server is listed.\nOther keys are sent as registration tags.")
         default Map<String, String> data() {
            return Map.of();
         }
      }
   }
}
