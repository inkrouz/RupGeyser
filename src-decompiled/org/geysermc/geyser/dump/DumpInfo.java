package org.geysermc.geyser.dump;

import com.google.common.hash.Hashing;
import com.google.common.io.ByteSource;
import com.google.common.io.Files;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.annotations.SerializedName;
import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Generated;
import org.geysermc.floodgate.util.DeviceOs;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.entity.custom.CustomEntityDefinition;
import org.geysermc.geyser.api.extension.Extension;
import org.geysermc.geyser.api.util.MinecraftVersion;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.pack.ResourcePackHolder;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.CommentedConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.InterfaceDefaultOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.SerializationException;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.AsteriskSerializer;
import org.geysermc.geyser.util.CpuUtils;
import org.geysermc.geyser.util.FileUtils;
import org.geysermc.geyser.util.WebUtils;

public class DumpInfo {
   private static final long MEGABYTE = 1048576L;
   private final DumpInfo.VersionInfo versionInfo = new DumpInfo.VersionInfo();
   private final int cpuCount = Runtime.getRuntime().availableProcessors();
   private final String cpuName = CpuUtils.tryGetProcessorName();
   private final Locale systemLocale = Locale.getDefault();
   private final String systemEncoding = Charset.defaultCharset().displayName();
   private final DumpInfo.GitInfo gitInfo = new DumpInfo.GitInfo(
      "-1", "916f0fb873d2e2624dbb7934b47ec6d41cfdace9".substring(0, 7), "916f0fb873d2e2624dbb7934b47ec6d41cfdace9", "master", ""
   );
   private Object config;
   private final Object2IntMap<DeviceOs> userPlatforms;
   private final int connectionAttempts;
   private final String hash;
   private final DumpInfo.RamInfo ramInfo;
   private DumpInfo.LogsInfo logsInfo;
   private final BootstrapDumpInfo bootstrapInfo;
   private final DumpInfo.FlagsInfo flagsInfo;
   private final List<DumpInfo.ExtensionInfo> extensionInfo;
   private final List<DumpInfo.PackInfo> packInfo;
   private final DumpInfo.MappingInfo mappingInfo;

   public DumpInfo(GeyserImpl geyser, boolean addLog) {
      try {
         ConfigurationOptions options = InterfaceDefaultOptions.addTo(
               ConfigurationOptions.defaults(),
               builder -> builder.addProcessor(AsteriskSerializer.Asterisk.class, String.class, AsteriskSerializer.CONFIGURATE_SERIALIZER)
                     .addProcessor(AsteriskSerializer.Secret.class, String.class, AsteriskSerializer.CONFIGURATE_SECRET)
            )
            .shouldCopyDefaults(false);
         ConfigurationNode configNode = CommentedConfigurationNode.root(options);
         configNode.set(geyser.config());
         this.config = this.toGson(configNode);
      } catch (SerializationException var8) {
         var8.printStackTrace();
         if (geyser.config().debugMode()) {
            var8.printStackTrace();
         }
      }

      String sha256Hash = "unknown";

      try {
         File file = new File(DumpInfo.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         ByteSource byteSource = Files.asByteSource(file);
         sha256Hash = byteSource.hash(Hashing.sha256()).toString();
      } catch (Exception var7) {
         if (geyser.config().debugMode()) {
            var7.printStackTrace();
         }
      }

      this.hash = sha256Hash;
      this.ramInfo = new DumpInfo.RamInfo();
      if (addLog) {
         this.logsInfo = new DumpInfo.LogsInfo(geyser);
      }

      this.userPlatforms = new Object2IntOpenHashMap<>();

      for (GeyserSession session : geyser.getSessionManager().getAllSessions()) {
         DeviceOs device = session.getClientData().getDeviceOs();
         this.userPlatforms.put(device, this.userPlatforms.getOrDefault(device, 0) + 1);
      }

      if (geyser.getGeyserServer() != null) {
         this.connectionAttempts = geyser.getGeyserServer().getConnectionAttempts();
      } else {
         this.connectionAttempts = 0;
      }

      this.bootstrapInfo = geyser.getBootstrap().getDumpInfo();
      this.flagsInfo = new DumpInfo.FlagsInfo();
      this.extensionInfo = new ArrayList<>();

      for (Extension extension : GeyserApi.api().extensionManager().extensions()) {
         this.extensionInfo
            .add(
               new DumpInfo.ExtensionInfo(
                  extension.isEnabled(),
                  extension.name(),
                  extension.description().version(),
                  extension.description().apiVersion(),
                  extension.description().main(),
                  extension.description().authors()
               )
            );
      }

      this.packInfo = ((Map)Registries.RESOURCE_PACKS.get()).values().stream().map(DumpInfo.PackInfo::new).toList();
      this.mappingInfo = new DumpInfo.MappingInfo(
         BlockRegistries.CUSTOM_BLOCKS.get().length,
         BlockRegistries.CUSTOM_SKULLS.get().size(),
         Registries.ITEMS.forVersion(GameProtocol.DEFAULT_BEDROCK_PROTOCOL).getCustomIdMappings().size(),
         Registries.BEDROCK_ENTITY_DEFINITIONS.get().values().stream().filter(def -> def instanceof CustomEntityDefinition).toArray().length
      );
   }

   private JsonElement toGson(ConfigurationNode node) {
      if (node.isMap()) {
         JsonObject object = new JsonObject();
         node.childrenMap().forEach((key, value) -> {
            JsonElement json = this.toGson(value);
            object.add(key.toString(), json);
         });
         return object;
      } else if (node.isList()) {
         JsonArray array = new JsonArray();
         node.childrenList().forEach(childNode -> array.add(this.toGson(childNode)));
         return array;
      } else {
         return this.convertRawScalar(node);
      }
   }

   private JsonElement convertRawScalar(ConfigurationNode node) {
      Object value = node.rawScalar();

      return (JsonElement)(switch (value) {
         case null -> JsonNull.INSTANCE;
         case Number n -> new JsonPrimitive(n);
         case Boolean b -> new JsonPrimitive(b);
         default -> new JsonPrimitive(value.toString());
      });
   }

   @Generated
   public DumpInfo.VersionInfo getVersionInfo() {
      return this.versionInfo;
   }

   @Generated
   public int getCpuCount() {
      return this.cpuCount;
   }

   @Generated
   public String getCpuName() {
      return this.cpuName;
   }

   @Generated
   public Locale getSystemLocale() {
      return this.systemLocale;
   }

   @Generated
   public String getSystemEncoding() {
      return this.systemEncoding;
   }

   @Generated
   public DumpInfo.GitInfo getGitInfo() {
      return this.gitInfo;
   }

   @Generated
   public Object getConfig() {
      return this.config;
   }

   @Generated
   public Object2IntMap<DeviceOs> getUserPlatforms() {
      return this.userPlatforms;
   }

   @Generated
   public int getConnectionAttempts() {
      return this.connectionAttempts;
   }

   @Generated
   public String getHash() {
      return this.hash;
   }

   @Generated
   public DumpInfo.RamInfo getRamInfo() {
      return this.ramInfo;
   }

   @Generated
   public DumpInfo.LogsInfo getLogsInfo() {
      return this.logsInfo;
   }

   @Generated
   public BootstrapDumpInfo getBootstrapInfo() {
      return this.bootstrapInfo;
   }

   @Generated
   public DumpInfo.FlagsInfo getFlagsInfo() {
      return this.flagsInfo;
   }

   @Generated
   public List<DumpInfo.ExtensionInfo> getExtensionInfo() {
      return this.extensionInfo;
   }

   @Generated
   public List<DumpInfo.PackInfo> getPackInfo() {
      return this.packInfo;
   }

   @Generated
   public DumpInfo.MappingInfo getMappingInfo() {
      return this.mappingInfo;
   }

   public static record ExtensionInfo(boolean enabled, String name, String version, String apiVersion, String main, List<String> authors) {
   }

   public static record FlagsInfo(List<String> flags) {
      public FlagsInfo() {
         this(ManagementFactory.getRuntimeMXBean().getInputArguments());
      }
   }

   public static record GitInfo(
      String buildNumber,
      @SerializedName("git.commit.id.abbrev") String commitHashAbbrev,
      @SerializedName("git.commit.id") String commitHash,
      @SerializedName("git.branch") String branchName,
      @SerializedName("git.remote.origin.url") String originUrl
   ) {
   }

   public static class LogsInfo {
      private String link;

      public LogsInfo(GeyserImpl geyser) {
         try {
            Map<String, String> fields = new HashMap<>();
            fields.put("content", FileUtils.readAllLines(geyser.getBootstrap().getLogsPath()).collect(Collectors.joining("\n")));
            JsonObject logData = new JsonParser().parse(WebUtils.postForm("https://api.mclo.gs/1/log", fields)).getAsJsonObject();
            this.link = logData.get("url").getAsString();
         } catch (IOException var4) {
         }
      }

      @Generated
      public String getLink() {
         return this.link;
      }
   }

   public static class MCInfo {
      private final List<String> bedrockVersions = GameProtocol.SUPPORTED_BEDROCK_VERSIONS.stream().map(MinecraftVersion::versionString).toList();
      private final List<Integer> bedrockProtocols = GameProtocol.SUPPORTED_BEDROCK_PROTOCOLS;
      private final int defaultBedrockProtocol = GameProtocol.DEFAULT_BEDROCK_PROTOCOL;
      private final List<String> javaVersions = GameProtocol.getJavaVersions();
      private final int javaProtocol = GameProtocol.getJavaProtocolVersion();

      MCInfo() {
      }

      @Generated
      public List<String> getBedrockVersions() {
         return this.bedrockVersions;
      }

      @Generated
      public List<Integer> getBedrockProtocols() {
         return this.bedrockProtocols;
      }

      @Generated
      public int getDefaultBedrockProtocol() {
         return this.defaultBedrockProtocol;
      }

      @Generated
      public List<String> getJavaVersions() {
         return this.javaVersions;
      }

      @Generated
      public int getJavaProtocol() {
         return this.javaProtocol;
      }
   }

   public static record MappingInfo(int customBlocks, int customSkulls, int customItems, int customEntities) {
   }

   public static class NetworkInfo {
      private final boolean dockerCheck;
      private String internalIP;

      NetworkInfo() {
         if (AsteriskSerializer.showSensitive) {
            try (Socket socket = new Socket()) {
               socket.connect(new InetSocketAddress("geysermc.org", 80));
               this.internalIP = socket.getLocalAddress().getHostAddress();
            } catch (IOException var7) {
               try {
                  this.internalIP = InetAddress.getLocalHost().getHostAddress();
               } catch (UnknownHostException var4) {
               }
            }
         } else {
            this.internalIP = "***";
         }

         this.dockerCheck = this.checkDockerBasic();
      }

      private boolean checkDockerBasic() {
         try {
            String OS = System.getProperty("os.name").toLowerCase();
            if (OS.contains("nix") || OS.contains("nux") || OS.indexOf("aix") > 0) {
               String output = new String(java.nio.file.Files.readAllBytes(Paths.get("/proc/1/cgroup")));
               if (output.contains("docker")) {
                  return true;
               }
            }
         } catch (Exception var3) {
         }

         return false;
      }

      @Generated
      public boolean isDockerCheck() {
         return this.dockerCheck;
      }

      @Generated
      public String getInternalIP() {
         return this.internalIP;
      }
   }

   public static record PackInfo(String name, String type, String size) {
      public PackInfo(ResourcePackHolder holder) {
         this(
            holder.pack().manifest().header().name(),
            holder.codec().getClass().getSimpleName(),
            String.format("%.2f MB", (float)holder.codec().size() / 1000000.0F)
         );
      }
   }

   public static record RamInfo(long free, long total, long max) {
      public RamInfo() {
         this(Runtime.getRuntime().freeMemory() / 1048576L, Runtime.getRuntime().totalMemory() / 1048576L, Runtime.getRuntime().maxMemory() / 1048576L);
      }
   }

   public static class VersionInfo {
      private final String name = "Geyser";
      private final String version = "2.11.3-SNAPSHOT (git-master-916f0fb)";
      private final String javaName = System.getProperty("java.vm.name");
      private final String javaVendor = System.getProperty("java.vendor");
      private final String javaVersion = ManagementFactory.getRuntimeMXBean().getVmVersion();
      private final String architecture = System.getProperty("os.arch");
      private final String operatingSystem = System.getProperty("os.name");
      private final String operatingSystemVersion = System.getProperty("os.version");
      private final DumpInfo.NetworkInfo network = new DumpInfo.NetworkInfo();
      private final DumpInfo.MCInfo mcInfo = new DumpInfo.MCInfo();

      VersionInfo() {
      }

      @Generated
      public String getName() {
         return this.name;
      }

      @Generated
      public String getVersion() {
         return this.version;
      }

      @Generated
      public String getJavaName() {
         return this.javaName;
      }

      @Generated
      public String getJavaVendor() {
         return this.javaVendor;
      }

      @Generated
      public String getJavaVersion() {
         return this.javaVersion;
      }

      @Generated
      public String getArchitecture() {
         return this.architecture;
      }

      @Generated
      public String getOperatingSystem() {
         return this.operatingSystem;
      }

      @Generated
      public String getOperatingSystemVersion() {
         return this.operatingSystemVersion;
      }

      @Generated
      public DumpInfo.NetworkInfo getNetwork() {
         return this.network;
      }

      @Generated
      public DumpInfo.MCInfo getMcInfo() {
         return this.mcInfo;
      }
   }
}
