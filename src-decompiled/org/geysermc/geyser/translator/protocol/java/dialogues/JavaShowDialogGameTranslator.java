package org.geysermc.geyser.translator.protocol.java.dialogues;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundShowDialogGamePacket;

@Translator(
   packet = ClientboundShowDialogGamePacket.class
)
public class JavaShowDialogGameTranslator extends PacketTranslator<ClientboundShowDialogGamePacket> {
   public void translate(GeyserSession session, ClientboundShowDialogGamePacket packet) {
      session.getDialogManager().openDialog(packet.getDialog());
   }
}
