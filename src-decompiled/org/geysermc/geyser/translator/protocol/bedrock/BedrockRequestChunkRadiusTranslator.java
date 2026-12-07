package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.RequestChunkRadiusPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import tel.inkro.patch.Gate;

@Translator(
   packet = RequestChunkRadiusPacket.class
)
public class BedrockRequestChunkRadiusTranslator extends PacketTranslator<RequestChunkRadiusPacket> {
   public void translate(GeyserSession session, RequestChunkRadiusPacket packet) {
      packet.setRadius(Gate.clampRadius(packet.getRadius()));
      session.setClientRenderDistance(packet.getRadius());
      if (session.isLoggedIn()) {
         session.sendJavaClientSettings();
      }
   }
}
