package org.geysermc.geyser;

import java.io.InputStream;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.command.CommandRegistry;
import org.geysermc.geyser.command.SubcommandProvider;
import org.geysermc.geyser.configuration.ConfigLoader;
import org.geysermc.geyser.configuration.GeyserConfig;
import org.geysermc.geyser.dump.BootstrapDumpInfo;
import org.geysermc.geyser.level.GeyserWorldManager;
import org.geysermc.geyser.level.WorldManager;
import org.geysermc.geyser.ping.IGeyserPingPassthrough;
import org.geysermc.geyser.util.metrics.MetricsPlatform;
import org.geysermc.geyser.util.metrics.ProvidedMetricsPlatform;

public interface GeyserBootstrap {
   GeyserWorldManager DEFAULT_CHUNK_MANAGER = new GeyserWorldManager();

   void onGeyserInitialize();

   void onGeyserEnable();

   void onGeyserDisable();

   void onGeyserShutdown();

   @NonNull
   PlatformType platformType();

   GeyserConfig config();

   GeyserLogger getGeyserLogger();

   CommandRegistry getCommandRegistry();

   @Nullable
   IGeyserPingPassthrough getGeyserPingPassthrough();

   @Nullable
   default SubcommandProvider getSubcommandProvider() {
      return null;
   }

   default WorldManager getWorldManager() {
      return DEFAULT_CHUNK_MANAGER;
   }

   Path getConfigFolder();

   default Path getSavedUserLoginsFolder() {
      return this.getConfigFolder();
   }

   BootstrapDumpInfo getDumpInfo();

   @Nullable
   default String getMinecraftServerVersion() {
      return null;
   }

   @Nullable
   default SocketAddress getSocketAddress() {
      return null;
   }

   default Path getLogsPath() {
      return Paths.get("logs/latest.log");
   }

   @NonNull
   String getServerPlatform();

   @Nullable
   default InputStream getResourceOrNull(String resource) {
      return GeyserBootstrap.class.getClassLoader().getResourceAsStream(resource);
   }

   @NonNull
   default InputStream getResourceOrThrow(@NonNull String resource) {
      InputStream stream = this.getResourceOrNull(resource);
      if (stream == null) {
         throw new AssertionError("Unable to find resource: " + resource);
      } else {
         return stream;
      }
   }

   @NonNull
   String getServerBindAddress();

   int getServerPort();

   boolean testFloodgatePluginPresent();

   Path getFloodgateKeyPath();

   @Nullable
   default MetricsPlatform createMetricsPlatform() {
      return new ProvidedMetricsPlatform();
   }

   default <T extends GeyserConfig> T loadConfig(Class<T> configClass) {
      return new ConfigLoader(this).createFolder().load(configClass);
   }
}
