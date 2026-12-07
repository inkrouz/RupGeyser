package org.geysermc.geyser.command.defaults;

import java.util.Collections;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;

public class StopCommand extends GeyserCommand {
   private final GeyserImpl geyser;

   public StopCommand(GeyserImpl geyser, String name, String description, String permission) {
      super(name, description, permission, TriState.NOT_SET);
      this.geyser = geyser;
      this.aliases = Collections.singletonList("shutdown");
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      this.geyser.getBootstrap().onGeyserShutdown();
   }
}
