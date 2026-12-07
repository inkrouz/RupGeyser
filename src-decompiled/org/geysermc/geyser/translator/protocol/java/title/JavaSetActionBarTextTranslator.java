package org.geysermc.geyser.translator.protocol.java.title;

import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket.Type;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetActionBarTextPacket;

@Translator(
   packet = ClientboundSetActionBarTextPacket.class
)
public class JavaSetActionBarTextTranslator extends PacketTranslator<ClientboundSetActionBarTextPacket> {
   public void translate(GeyserSession session, ClientboundSetActionBarTextPacket packet) {
      String text;
      if (packet.getText() == null) {
         text = " ";
      } else {
         text = MessageTranslator.convertMessage(packet.getText(), session.locale());
      }

      SetTitlePacket titlePacket = new SetTitlePacket();
      titlePacket.setType(Type.ACTIONBAR);
      titlePacket.setText(text);
      titlePacket.setXuid("");
      titlePacket.setPlatformOnlineId("");
      session.sendUpstreamPacket(titlePacket);
   }
}
