package org.geysermc.geyser.command.defaults;

import java.util.Objects;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.ClientCommand;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundClientCommandPacket;

public class StatisticsCommand extends GeyserCommand {
   public StatisticsCommand(String name, String description, String permission) {
      super(name, description, permission, TriState.TRUE, true, true);
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      GeyserSession session = Objects.requireNonNull(context.sender().connection());
      session.setWaitingForStatistics(true);
      ServerboundClientCommandPacket packet = new ServerboundClientCommandPacket(ClientCommand.REQUEST_STATS);
      session.sendDownstreamGamePacket(packet);
   }
}
