package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bean;

import java.util.Collections;
import java.util.List;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.Command;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandFactory;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.execution.CommandExecutionHandler;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.meta.CommandMeta;

@API(
   status = Status.STABLE
)
public abstract class CommandBean<C> implements CommandExecutionHandler<C>, CommandFactory<C> {
   protected CommandBean() {
   }

   @NonNull
   @Override
   public List<Command<? extends C>> createCommands(@NonNull final CommandManager<C> commandManager) {
      Command.Builder<C> builder = commandManager.commandBuilder(this.properties().name(), this.properties().aliases(), this.meta()).handler(this);
      return Collections.singletonList(this.configure(builder).build());
   }

   @NonNull
   protected CommandMeta meta() {
      return CommandMeta.builder().build();
   }

   @NonNull
   protected abstract CommandProperties properties();

   @NonNull
   protected abstract Command.Builder<? extends C> configure(@NonNull Command.Builder<C> builder);

   @Override
   public void execute(@NonNull final CommandContext<C> commandContext) {
   }
}
