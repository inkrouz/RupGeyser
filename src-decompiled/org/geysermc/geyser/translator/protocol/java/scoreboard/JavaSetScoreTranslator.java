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
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetScorePacket;

@Translator(
   packet = ClientboundSetScorePacket.class
)
public class JavaSetScoreTranslator extends PacketTranslator<ClientboundSetScorePacket> {
   private static final boolean SHOW_SCOREBOARD_LOGS = Boolean.parseBoolean(System.getProperty("Geyser.ShowScoreboardLogs", "true"));
   private final GeyserLogger logger = GeyserImpl.getInstance().getLogger();

   public void translate(GeyserSession session, ClientboundSetScorePacket packet) {
      if (this.logger.isDebug()) {
         this.logger.debug("Score packet (" + session.bedrockUsername() + "): " + packet);
      }

      WorldCache worldCache = session.getWorldCache();
      Scoreboard scoreboard = worldCache.getScoreboard();
      int pps = worldCache.increaseAndGetScoreboardPacketsPerSecond();
      Objective objective = scoreboard.getObjective(packet.getObjective());
      if (objective == null) {
         if (SHOW_SCOREBOARD_LOGS) {
            this.logger
               .info(
                  String.format(
                     "Tried to update score %s for %s without the existence of its requested objective %s",
                     packet.getOwner(),
                     session.javaUsername(),
                     packet.getObjective()
                  )
               );
         }
      } else {
         objective.setScore(packet.getOwner(), packet.getValue(), packet.getDisplay(), packet.getNumberFormat());
         if (pps < ScoreboardUpdater.FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD) {
            scoreboard.onUpdate();
         }
      }
   }
}
