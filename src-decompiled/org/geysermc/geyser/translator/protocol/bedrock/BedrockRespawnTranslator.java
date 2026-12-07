package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket.State;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.ClientCommand;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundClientCommandPacket;

@Translator(
   packet = RespawnPacket.class
)
public class BedrockRespawnTranslator extends PacketTranslator<RespawnPacket> {
   public void translate(GeyserSession session, RespawnPacket packet) {
      if (packet.getState() == State.CLIENT_READY) {
         ServerboundClientCommandPacket javaRespawnPacket = new ServerboundClientCommandPacket(ClientCommand.PERFORM_RESPAWN);
         session.sendDownstreamGamePacket(javaRespawnPacket);
      }
   }
}
