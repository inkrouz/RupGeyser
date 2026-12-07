package org.geysermc.geyser.translator.protocol.java.level;

import org.cloudburstmc.protocol.bedrock.packet.OpenSignPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundOpenSignEditorPacket;

@Translator(
   packet = ClientboundOpenSignEditorPacket.class
)
public class JavaOpenSignEditorTranslator extends PacketTranslator<ClientboundOpenSignEditorPacket> {
   public void translate(GeyserSession session, ClientboundOpenSignEditorPacket packet) {
      OpenSignPacket openSignPacket = new OpenSignPacket();
      openSignPacket.setPosition(packet.getPosition());
      openSignPacket.setFrontSide(packet.isFrontText());
      session.sendUpstreamPacket(openSignPacket);
      session.getWorldCache().setEditingSignOnFront(packet.isFrontText());
   }
}
