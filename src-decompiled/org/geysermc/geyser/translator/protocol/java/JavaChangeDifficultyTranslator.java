package org.geysermc.geyser.translator.protocol.java;

import org.cloudburstmc.protocol.bedrock.packet.SetDifficultyPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.setting.Difficulty;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundChangeDifficultyPacket;

@Translator(
   packet = ClientboundChangeDifficultyPacket.class
)
public class JavaChangeDifficultyTranslator extends PacketTranslator<ClientboundChangeDifficultyPacket> {
   public void translate(GeyserSession session, ClientboundChangeDifficultyPacket packet) {
      Difficulty difficulty = packet.getDifficulty();
      session.getWorldCache().setDifficulty(difficulty);
      if (difficulty == Difficulty.PEACEFUL) {
         difficulty = Difficulty.EASY;
      }

      SetDifficultyPacket setDifficultyPacket = new SetDifficultyPacket();
      setDifficultyPacket.setDifficulty(difficulty.ordinal());
      session.sendUpstreamPacket(setDifficultyPacket);
   }
}
