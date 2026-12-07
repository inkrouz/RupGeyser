package org.geysermc.geyser.command.defaults;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.session.GeyserSession;

public class GameruleCommand extends GeyserCommand {
   public GameruleCommand(@NonNull String name, @NonNull String description, @NonNull String permission) {
      super(name, description, permission, TriState.NOT_SET, true, true);
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      GeyserSession session = context.sender().connection();
      if (session != null) {
         session.getGameRuleHandler().requestGamerules();
      }
   }
}
