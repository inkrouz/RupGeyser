package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.StatisticsUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundAwardStatsPacket;

@Translator(
   packet = ClientboundAwardStatsPacket.class
)
public class JavaAwardStatsTranslator extends PacketTranslator<ClientboundAwardStatsPacket> {
   public void translate(GeyserSession session, ClientboundAwardStatsPacket packet) {
      session.updateStatistics(packet.getStatistics());
      if (session.isWaitingForStatistics()) {
         session.setWaitingForStatistics(false);
         StatisticsUtils.buildAndSendStatisticsMenu(session);
      }
   }
}
