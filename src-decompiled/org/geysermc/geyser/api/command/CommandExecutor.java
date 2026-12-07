package org.geysermc.geyser.api.command;

public interface CommandExecutor<T extends CommandSource> {
   void execute(T source, Command command, String[] args);
}
