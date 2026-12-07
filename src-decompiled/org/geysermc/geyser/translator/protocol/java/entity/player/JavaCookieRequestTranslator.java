package org.geysermc.geyser.translator.protocol.java.entity.player;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.cookie.clientbound.ClientboundCookieRequestPacket;
import org.geysermc.mcprotocollib.protocol.packet.cookie.serverbound.ServerboundCookieResponsePacket;

@Translator(
   packet = ClientboundCookieRequestPacket.class
)
public class JavaCookieRequestTranslator extends PacketTranslator<ClientboundCookieRequestPacket> {
   public void translate(GeyserSession session, ClientboundCookieRequestPacket packet) {
      ServerboundCookieResponsePacket responsePacket = new ServerboundCookieResponsePacket(
         packet.getKey(), session.getCookies().get(packet.getKey().asString())
      );
      session.sendDownstreamPacket(responsePacket);
   }
}
