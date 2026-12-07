package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundPlayerChatPacket;

@Translator(
   packet = ClientboundPlayerChatPacket.class
)
public class JavaPlayerChatTranslator extends PacketTranslator<ClientboundPlayerChatPacket> {
   public void translate(GeyserSession session, ClientboundPlayerChatPacket packet) {
      Component message = (Component)(packet.getUnsignedContent() == null ? Component.text(packet.getContent()) : packet.getUnsignedContent());
      MessageTranslator.handleChatPacket(session, message, packet.getChatType(), packet.getTargetName(), packet.getName(), packet.getSender());
   }
}
