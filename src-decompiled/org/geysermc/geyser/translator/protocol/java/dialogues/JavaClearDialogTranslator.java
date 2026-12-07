package org.geysermc.geyser.translator.protocol.java.dialogues;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundClearDialogPacket;

@Translator(
   packet = ClientboundClearDialogPacket.class
)
public class JavaClearDialogTranslator extends PacketTranslator<ClientboundClearDialogPacket> {
   public void translate(GeyserSession session, ClientboundClearDialogPacket packet) {
      session.getDialogManager().close();
   }
}
