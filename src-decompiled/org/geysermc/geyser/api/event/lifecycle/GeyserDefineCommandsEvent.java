package org.geysermc.geyser.api.event.lifecycle;

import java.util.Map;
import org.geysermc.event.Event;
import org.geysermc.geyser.api.command.Command;

public interface GeyserDefineCommandsEvent extends Event {
   void register(Command command);

   Map<String, Command> commands();
}
