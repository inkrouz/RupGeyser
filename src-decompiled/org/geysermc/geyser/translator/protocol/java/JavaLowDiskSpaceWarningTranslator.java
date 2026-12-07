package org.geysermc.geyser.translator.protocol.java;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLowDiskSpaceWarningPacket;

@Translator(
   packet = ClientboundLowDiskSpaceWarningPacket.class
)
public class JavaLowDiskSpaceWarningTranslator extends PacketTranslator<ClientboundLowDiskSpaceWarningPacket> {
   private static final Component LOW_DISK_SPACE = Component.translatable("chunk.toast.lowDiskSpace");
   private static final Component LOW_DISK_SPACE_DESCRIPTION = Component.translatable("chunk.toast.lowDiskSpace.description");

   public void translate(GeyserSession session, ClientboundLowDiskSpaceWarningPacket packet) {
      session.sendToast(
         MessageTranslator.convertMessage(LOW_DISK_SPACE, session.locale()), MessageTranslator.convertMessage(LOW_DISK_SPACE_DESCRIPTION, session.locale())
      );
   }
}
