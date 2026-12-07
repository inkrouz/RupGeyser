package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.type.MinecartEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundMoveMinecartPacket;

@Translator(
   packet = ClientboundMoveMinecartPacket.class
)
public class JavaMoveMinecartTranslator extends PacketTranslator<ClientboundMoveMinecartPacket> {
   public void translate(GeyserSession session, ClientboundMoveMinecartPacket packet) {
      if (!packet.getLerpSteps().isEmpty() && session.getEntityCache().getEntityByJavaId(packet.getEntityId()) instanceof MinecartEntity minecart) {
         minecart.handleMinecartMovePacket(packet);
      }
   }
}
