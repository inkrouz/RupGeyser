package org.geysermc.geyser.translator.protocol.bedrock.entity.player;

import org.cloudburstmc.protocol.bedrock.packet.SetDifficultyPacket;
import org.geysermc.geyser.Permissions;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.setting.Difficulty;

@Translator(
   packet = SetDifficultyPacket.class
)
public class BedrockSetDifficultyTranslator extends PacketTranslator<SetDifficultyPacket> {
   public void translate(GeyserSession session, SetDifficultyPacket packet) {
      if (session.getOpPermissionLevel() >= 2
         && session.hasPermission(Permissions.SERVER_SETTINGS)
         && packet.getDifficulty() != session.getWorldCache().getDifficulty().ordinal()) {
         session.getGeyser().getWorldManager().setDifficulty(session, Difficulty.from(packet.getDifficulty()));
      }
   }
}
