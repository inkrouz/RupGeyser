package org.geysermc.geyser.api.event.lifecycle;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.geysermc.event.Event;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.pack.option.ResourcePackOption;
import org.jspecify.annotations.Nullable;

public abstract class GeyserDefineResourcePacksEvent implements Event {
   public abstract List<ResourcePack> resourcePacks();

   public abstract void register(ResourcePack pack, ResourcePackOption<?>... options);

   public abstract void registerOptions(UUID uuid, ResourcePackOption<?>... options);

   public abstract Collection<ResourcePackOption<?>> options(UUID uuid);

   @Nullable
   public abstract ResourcePackOption<?> option(UUID uuid, ResourcePackOption.Type type);

   public abstract void unregister(UUID uuid);
}
