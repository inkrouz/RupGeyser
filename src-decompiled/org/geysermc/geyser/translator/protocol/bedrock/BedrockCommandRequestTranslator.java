package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.CommandRequestPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;

@Translator(
   packet = CommandRequestPacket.class
)
public class BedrockCommandRequestTranslator extends PacketTranslator<CommandRequestPacket> {
   public void translate(GeyserSession session, CommandRequestPacket packet) {
      String message = MessageTranslator.convertIncomingToPlainText(MessageTranslator.normalizeSpace(packet.getCommand()));
      if (!message.isBlank()) {
         if (message.startsWith("/")) {
            session.sendCommand(message.substring(1));
         }
      }
   }
}
