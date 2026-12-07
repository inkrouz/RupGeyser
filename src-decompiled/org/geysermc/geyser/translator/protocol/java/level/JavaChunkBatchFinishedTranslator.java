package org.geysermc.geyser.translator.protocol.java.level;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundChunkBatchFinishedPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundChunkBatchReceivedPacket;

@Translator(
   packet = ClientboundChunkBatchFinishedPacket.class
)
public class JavaChunkBatchFinishedTranslator extends PacketTranslator<ClientboundChunkBatchFinishedPacket> {
   public void translate(GeyserSession session, ClientboundChunkBatchFinishedPacket packet) {
      session.sendDownstreamGamePacket(new ServerboundChunkBatchReceivedPacket(20.0F));
   }
}
