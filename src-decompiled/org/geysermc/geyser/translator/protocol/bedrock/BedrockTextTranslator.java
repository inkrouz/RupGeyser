package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;

@Translator(
   packet = TextPacket.class
)
public class BedrockTextTranslator extends PacketTranslator<TextPacket> {
   public void translate(GeyserSession session, TextPacket packet) {
      String message = MessageTranslator.convertIncomingToPlainText(MessageTranslator.normalizeSpace(packet.getMessage()));
      if (!message.isBlank()) {
         if (message.startsWith("/")) {
            session.sendCommand(message.substring(1));
         } else if (!MessageTranslator.isTooLong(message, session)) {
            session.sendChat(message);
         }
      }
   }
}
