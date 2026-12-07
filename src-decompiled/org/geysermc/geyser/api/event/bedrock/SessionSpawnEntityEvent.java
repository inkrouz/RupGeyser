package org.geysermc.geyser.api.event.bedrock;

import java.util.function.Consumer;
import org.geysermc.event.Cancellable;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.geysermc.geyser.api.entity.type.GeyserEntity;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Experimental
public abstract class SessionSpawnEntityEvent extends ConnectionEvent implements Cancellable {
   @Internal
   public SessionSpawnEntityEvent(GeyserConnection connection) {
      super(connection);
   }

   @Experimental
   @Nullable
   public abstract GeyserEntityDefinition definition();

   @Experimental
   public abstract void definition(@Nullable GeyserEntityDefinition definition);

   @Experimental
   public abstract void preSpawnConsumer(Consumer<GeyserEntity> consumer);
}
