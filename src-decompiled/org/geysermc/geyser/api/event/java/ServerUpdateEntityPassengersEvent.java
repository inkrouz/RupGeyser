package org.geysermc.geyser.api.event.java;

import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.entity.type.GeyserEntity;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.Internal;

@Experimental
public abstract class ServerUpdateEntityPassengersEvent extends ConnectionEvent {
   @Experimental
   public abstract GeyserEntity vehicle();

   @Internal
   public ServerUpdateEntityPassengersEvent(GeyserConnection connection) {
      super(connection);
   }

   @Experimental
   public abstract static class Dismount extends ServerUpdateEntityPassengersEvent {
      @Internal
      public Dismount(GeyserConnection connection) {
         super(connection);
      }

      @Experimental
      public abstract GeyserEntity removedPassenger();
   }

   @Experimental
   public abstract static class Mount extends ServerUpdateEntityPassengersEvent {
      @Internal
      public Mount(GeyserConnection connection) {
         super(connection);
      }

      @Experimental
      public abstract GeyserEntity addedPassenger();
   }
}
