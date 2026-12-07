package org.geysermc.geyser.translator.protocol.java.scoreboard;

import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.scoreboard.Scoreboard;
import org.geysermc.geyser.scoreboard.ScoreboardUpdater;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldCache;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetDisplayObjectivePacket;

@Translator(
   packet = ClientboundSetDisplayObjectivePacket.class
)
public class JavaSetDisplayObjectiveTranslator extends PacketTranslator<ClientboundSetDisplayObjectivePacket> {
   private final GeyserLogger logger = GeyserImpl.getInstance().getLogger();

   public void translate(GeyserSession session, ClientboundSetDisplayObjectivePacket packet) {
      if (this.logger.isDebug()) {
         this.logger.debug("Set display objective packet (" + session.bedrockUsername() + "): " + packet);
      }

      WorldCache worldCache = session.getWorldCache();
      Scoreboard scoreboard = worldCache.getScoreboard();
      int pps = worldCache.increaseAndGetScoreboardPacketsPerSecond();
      scoreboard.displayObjective(packet.getName(), packet.getPosition());
      if (pps < ScoreboardUpdater.FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD) {
         scoreboard.onUpdate();
      }
   }
}
