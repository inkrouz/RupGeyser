package org.geysermc.geyser.translator.protocol.java.scoreboard;

import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.scoreboard.Objective;
import org.geysermc.geyser.scoreboard.Scoreboard;
import org.geysermc.geyser.scoreboard.ScoreboardUpdater;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldCache;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ObjectiveAction;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetObjectivePacket;

@Translator(
   packet = ClientboundSetObjectivePacket.class
)
public class JavaSetObjectiveTranslator extends PacketTranslator<ClientboundSetObjectivePacket> {
   private final GeyserLogger logger = GeyserImpl.getInstance().getLogger();

   public void translate(GeyserSession session, ClientboundSetObjectivePacket packet) {
      if (this.logger.isDebug()) {
         this.logger
            .debug(
               "Set objective packet ("
                  + session.bedrockUsername()
                  + "): "
                  + packet.getName()
                  + " "
                  + packet.getAction()
                  + " "
                  + packet.getType()
                  + " "
                  + packet.getNumberFormat()
            );
      }

      WorldCache worldCache = session.getWorldCache();
      Scoreboard scoreboard = worldCache.getScoreboard();
      int pps = worldCache.increaseAndGetScoreboardPacketsPerSecond();
      Objective objective;
      if (packet.getAction() == ObjectiveAction.ADD) {
         objective = scoreboard.registerNewObjective(packet.getName());
      } else {
         objective = scoreboard.getObjective(packet.getName());
      }

      if (objective != null) {
         switch (packet.getAction()) {
            case ADD:
            case UPDATE:
               objective.updateProperties(packet.getDisplayName(), packet.getType(), packet.getNumberFormat());
               break;
            case REMOVE:
               scoreboard.removeObjective(objective);
         }

         if (objective.hasDisplaySlot()) {
            if (pps < ScoreboardUpdater.FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD) {
               scoreboard.onUpdate();
            }
         }
      }
   }
}
