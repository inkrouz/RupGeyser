package org.geysermc.geyser.command.defaults;

import java.util.stream.Collectors;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;

public class ListCommand extends GeyserCommand {
   private final GeyserImpl geyser;

   public ListCommand(GeyserImpl geyser, String name, String description, String permission) {
      super(name, description, permission, TriState.NOT_SET);
      this.geyser = geyser;
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      GeyserCommandSource source = context.sender();
      String message = GeyserLocale.getPlayerLocaleString(
         "geyser.commands.list.message",
         source.locale(),
         this.geyser.getSessionManager().size(),
         this.geyser.getSessionManager().getAllSessions().stream().map(GeyserSession::bedrockUsername).collect(Collectors.joining(" "))
      );
      source.sendMessage(message);
   }
}
