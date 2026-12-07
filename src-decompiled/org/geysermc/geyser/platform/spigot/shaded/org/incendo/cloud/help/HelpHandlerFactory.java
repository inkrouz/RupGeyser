package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.help;

import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;

@API(
   status = Status.STABLE
)
public interface HelpHandlerFactory<C> {
   @NonNull
   static <C> HelpHandlerFactory<C> standard(@NonNull final CommandManager<C> commandManager) {
      return new StandardHelpHandlerFactory<>(commandManager);
   }

   @NonNull
   HelpHandler<C> createHelpHandler(@NonNull CommandPredicate<C> filter);
}
