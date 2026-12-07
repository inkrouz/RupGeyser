package org.geysermc.geyser.api.event.bedrock;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.pack.option.ResourcePackOption;
import org.jspecify.annotations.Nullable;

public abstract class SessionLoadResourcePacksEvent extends ConnectionEvent {
   public SessionLoadResourcePacksEvent(GeyserConnection connection) {
      super(connection);
   }

   public abstract List<ResourcePack> resourcePacks();

   @Deprecated
   public abstract boolean register(ResourcePack pack);

   public abstract void register(ResourcePack pack, ResourcePackOption<?>... options);

   public abstract void registerOptions(UUID uuid, ResourcePackOption<?>... options);

   public abstract Collection<ResourcePackOption<?>> options(UUID uuid);

   @Nullable
   public abstract ResourcePackOption<?> option(UUID uuid, ResourcePackOption.Type type);

   public abstract boolean unregister(UUID uuid);

   public abstract void allowVibrantVisuals(boolean enabled);
}
