package org.geysermc.geyser.api.event.java;

import java.util.UUID;
import org.geysermc.event.Cancellable;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.entity.definition.JavaEntityType;
import org.geysermc.geyser.api.event.bedrock.SessionSpawnEntityEvent;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.Internal;

@Experimental
public abstract class ServerSpawnEntityEvent extends SessionSpawnEntityEvent implements Cancellable {
   @Internal
   public ServerSpawnEntityEvent(GeyserConnection connection) {
      super(connection);
   }

   @Experimental
   public abstract int entityId();

   @Experimental
   public abstract UUID uuid();

   @Experimental
   public abstract JavaEntityType entityType();
}
