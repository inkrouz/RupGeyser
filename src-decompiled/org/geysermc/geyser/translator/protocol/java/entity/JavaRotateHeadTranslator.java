package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundRotateHeadPacket;

@Translator(
   packet = ClientboundRotateHeadPacket.class
)
public class JavaRotateHeadTranslator extends PacketTranslator<ClientboundRotateHeadPacket> {
   public void translate(GeyserSession session, ClientboundRotateHeadPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         entity.updateHeadLookRotation(packet.getHeadYaw());
      }
   }
}
