package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.ShowCreditsPacket;
import org.cloudburstmc.protocol.bedrock.packet.ShowCreditsPacket.Status;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.ClientCommand;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundClientCommandPacket;

@Translator(
   packet = ShowCreditsPacket.class
)
public class BedrockShowCreditsTranslator extends PacketTranslator<ShowCreditsPacket> {
   public void translate(GeyserSession session, ShowCreditsPacket packet) {
      if (packet.getStatus() == Status.END_CREDITS) {
         ServerboundClientCommandPacket javaRespawnPacket = new ServerboundClientCommandPacket(ClientCommand.PERFORM_RESPAWN);
         session.sendDownstreamGamePacket(javaRespawnPacket);
      }
   }
}
