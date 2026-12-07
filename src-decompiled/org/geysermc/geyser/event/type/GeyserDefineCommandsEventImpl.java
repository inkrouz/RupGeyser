package org.geysermc.geyser.event.type;

import java.util.Collections;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.command.Command;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCommandsEvent;

public abstract class GeyserDefineCommandsEventImpl implements GeyserDefineCommandsEvent {
   private final Map<String, Command> commands;

   public GeyserDefineCommandsEventImpl(Map<String, ? extends Command> commands) {
      this.commands = Collections.unmodifiableMap(commands);
   }

   @NonNull
   @Override
   public Map<String, Command> commands() {
      return this.commands;
   }
}
