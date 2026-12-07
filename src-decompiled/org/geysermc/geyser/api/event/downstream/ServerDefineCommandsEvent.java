package org.geysermc.geyser.api.event.downstream;

import java.util.Set;
import org.geysermc.event.Cancellable;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;

@Deprecated(
   forRemoval = true
)
public class ServerDefineCommandsEvent extends ConnectionEvent implements Cancellable {
   private final Set<? extends ServerDefineCommandsEvent.CommandInfo> commands;
   private boolean cancelled;

   public ServerDefineCommandsEvent(GeyserConnection connection, Set<? extends ServerDefineCommandsEvent.CommandInfo> commands) {
      super(connection);
      this.commands = commands;
   }

   public Set<? extends ServerDefineCommandsEvent.CommandInfo> commands() {
      return this.commands;
   }

   @Override
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Override
   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }

   @Deprecated(
      forRemoval = true
   )
   public interface CommandInfo {
      String name();

      String description();
   }
}
