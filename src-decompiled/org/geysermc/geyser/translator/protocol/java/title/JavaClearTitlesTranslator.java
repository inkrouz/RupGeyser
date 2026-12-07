package org.geysermc.geyser.translator.protocol.java.title;

import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket.Type;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundClearTitlesPacket;

@Translator(
   packet = ClientboundClearTitlesPacket.class
)
public class JavaClearTitlesTranslator extends PacketTranslator<ClientboundClearTitlesPacket> {
   public void translate(GeyserSession session, ClientboundClearTitlesPacket packet) {
      SetTitlePacket titlePacket = new SetTitlePacket();
      titlePacket.setType(Type.CLEAR);
      titlePacket.setText("");
      titlePacket.setXuid("");
      titlePacket.setPlatformOnlineId("");
      session.sendUpstreamPacket(titlePacket);
      if (packet.isResetTimes()) {
         session.getWorldCache().resetTitleTimes(true);
      }
   }
}
