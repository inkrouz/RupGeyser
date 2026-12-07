package org.geysermc.geyser.translator.protocol.java.title;

import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket.Type;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetSubtitleTextPacket;

@Translator(
   packet = ClientboundSetSubtitleTextPacket.class
)
public class JavaSetSubtitleTextTranslator extends PacketTranslator<ClientboundSetSubtitleTextPacket> {
   public void translate(GeyserSession session, ClientboundSetSubtitleTextPacket packet) {
      String text;
      if (packet.getText() == null) {
         text = " ";
      } else {
         text = MessageTranslator.convertMessage(packet.getText(), session.locale());
      }

      SetTitlePacket titlePacket = new SetTitlePacket();
      titlePacket.setType(Type.SUBTITLE);
      titlePacket.setText(text);
      titlePacket.setXuid("");
      titlePacket.setPlatformOnlineId("");
      session.sendUpstreamPacket(titlePacket);
   }
}
