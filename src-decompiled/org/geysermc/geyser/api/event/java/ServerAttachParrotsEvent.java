package org.geysermc.geyser.api.event.java;

import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.entity.type.player.GeyserPlayerEntity;
import org.geysermc.geyser.api.event.bedrock.SessionSpawnEntityEvent;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.Internal;

@Experimental
public abstract class ServerAttachParrotsEvent extends SessionSpawnEntityEvent {
   @Internal
   public ServerAttachParrotsEvent(GeyserConnection connection) {
      super(connection);
   }

   @Experimental
   public abstract GeyserPlayerEntity player();

   @Experimental
   public abstract int variant();

   @Experimental
   public abstract boolean right();
}
