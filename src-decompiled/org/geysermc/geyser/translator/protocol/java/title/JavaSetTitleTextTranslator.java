package org.geysermc.geyser.translator.protocol.java.title;

import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket.Type;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetTitleTextPacket;

@Translator(
   packet = ClientboundSetTitleTextPacket.class
)
public class JavaSetTitleTextTranslator extends PacketTranslator<ClientboundSetTitleTextPacket> {
   public void translate(GeyserSession session, ClientboundSetTitleTextPacket packet) {
      session.getWorldCache().synchronizeCorrectTitleTimes();
      String text;
      if (packet.getText() != null && !Component.empty().equals(packet.getText())) {
         text = MessageTranslator.convertMessage(packet.getText(), session.locale());
      } else {
         text = " ";
      }

      SetTitlePacket titlePacket = new SetTitlePacket();
      titlePacket.setType(Type.TITLE);
      titlePacket.setText(text);
      titlePacket.setXuid("");
      titlePacket.setPlatformOnlineId("");
      session.sendUpstreamPacket(titlePacket);
   }
}
