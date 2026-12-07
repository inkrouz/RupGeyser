package org.geysermc.geyser.api;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.geysermc.api.Geyser;
import org.geysermc.api.GeyserApiBase;
import org.geysermc.api.util.ApiVersion;
import org.geysermc.geyser.api.command.CommandSource;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.EventBus;
import org.geysermc.geyser.api.event.EventRegistrar;
import org.geysermc.geyser.api.extension.ExtensionManager;
import org.geysermc.geyser.api.network.BedrockListener;
import org.geysermc.geyser.api.network.RemoteServer;
import org.geysermc.geyser.api.util.MinecraftVersion;
import org.geysermc.geyser.api.util.PlatformType;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface GeyserApi extends GeyserApiBase {
   @Nullable
   GeyserConnection connectionByUuid(UUID uuid);

   @Nullable
   GeyserConnection connectionByXuid(String xuid);

   @Override
   List<? extends GeyserConnection> onlineConnections();

   ExtensionManager extensionManager();

   <R extends T, T> R provider(Class<T> apiClass, Object... args);

   EventBus<EventRegistrar> eventBus();

   RemoteServer defaultRemoteServer();

   BedrockListener bedrockListener();

   Path configDirectory();

   Path packDirectory();

   PlatformType platformType();

   MinecraftVersion supportedJavaVersion();

   List<MinecraftVersion> supportedBedrockVersions();

   CommandSource consoleCommandSource();

   static GeyserApi api() {
      return Geyser.api(GeyserApi.class);
   }

   default ApiVersion geyserApiVersion() {
      return BuildData.API_VERSION;
   }
}
