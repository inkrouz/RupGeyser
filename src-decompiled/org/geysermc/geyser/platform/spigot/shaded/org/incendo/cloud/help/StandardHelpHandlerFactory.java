package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.help;

import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;

@API(
   status = Status.INTERNAL,
   consumers = {"org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.*"}
)
final class StandardHelpHandlerFactory<C> implements HelpHandlerFactory<C> {
   private final CommandManager<C> commandManager;

   StandardHelpHandlerFactory(@NonNull final CommandManager<C> commandManager) {
      this.commandManager = commandManager;
   }

   @NonNull
   @Override
   public HelpHandler<C> createHelpHandler(@NonNull final CommandPredicate<C> filter) {
      return new StandardHelpHandler<>(this.commandManager, filter);
   }
}
