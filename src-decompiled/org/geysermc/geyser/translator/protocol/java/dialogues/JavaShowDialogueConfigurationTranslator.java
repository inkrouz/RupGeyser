package org.geysermc.geyser.translator.protocol.java.dialogues;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.packet.configuration.clientbound.ClientboundShowDialogConfigurationPacket;

@Translator(
   packet = ClientboundShowDialogConfigurationPacket.class
)
public class JavaShowDialogueConfigurationTranslator extends PacketTranslator<ClientboundShowDialogConfigurationPacket> {
   public void translate(GeyserSession session, ClientboundShowDialogConfigurationPacket packet) {
      session.prepareForConfigurationForm();
      session.getDialogManager().openDialog(Holder.ofCustom(packet.getDialog()));
   }
}
