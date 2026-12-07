package org.geysermc.geyser.command.defaults;

import java.util.Objects;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.MinecraftLocale;

public class AdvancedTooltipsCommand extends GeyserCommand {
   public AdvancedTooltipsCommand(String name, String description, String permission) {
      super(name, description, permission, TriState.TRUE, true, true);
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      GeyserSession session = Objects.requireNonNull(context.sender().connection());
      String onOrOff = session.isAdvancedTooltips() ? "off" : "on";
      session.setAdvancedTooltips(!session.isAdvancedTooltips());
      session.sendMessage(
         "§l§e"
            + MinecraftLocale.getLocaleString("debug.prefix", session.locale())
            + " §r"
            + MinecraftLocale.getLocaleString("debug.advanced_tooltips." + onOrOff, session.locale())
      );
      session.getPlayerInventoryHolder().updateInventory();
   }
}
