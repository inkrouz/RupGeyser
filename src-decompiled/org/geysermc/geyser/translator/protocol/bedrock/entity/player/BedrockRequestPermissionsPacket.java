package org.geysermc.geyser.translator.protocol.bedrock.entity.player;

import org.cloudburstmc.protocol.bedrock.packet.RequestPermissionsPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;

@Translator(
   packet = RequestPermissionsPacket.class
)
public class BedrockRequestPermissionsPacket extends PacketTranslator<RequestPermissionsPacket> {
   public void translate(GeyserSession session, RequestPermissionsPacket packet) {
      session.sendAdventureSettings();
   }
}
