package org.geysermc.geyser.command.defaults;

import java.util.concurrent.TimeUnit;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.text.GeyserLocale;

public class ReloadCommand extends GeyserCommand {
   private final GeyserImpl geyser;

   public ReloadCommand(GeyserImpl geyser, String name, String description, String permission) {
      super(name, description, permission, TriState.NOT_SET);
      this.geyser = geyser;
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      GeyserCommandSource source = context.sender();
      source.sendMessage(GeyserLocale.getPlayerLocaleString("geyser.commands.reload.message", source.locale()));
      this.geyser.getSessionManager().disconnectAll("geyser.commands.reload.kick");
      this.geyser.getScheduledThread().schedule(this.geyser::reloadGeyser, 10L, TimeUnit.MILLISECONDS);
   }
}
