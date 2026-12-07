package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.type.LivingEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundUpdateAttributesPacket;

@Translator(
   packet = ClientboundUpdateAttributesPacket.class
)
public class JavaUpdateAttributesTranslator extends PacketTranslator<ClientboundUpdateAttributesPacket> {
   public void translate(GeyserSession session, ClientboundUpdateAttributesPacket packet) {
      if (session.getEntityCache().getEntityByJavaId(packet.getEntityId()) instanceof LivingEntity livingEntity) {
         livingEntity.updateBedrockAttributes(session, packet.getAttributes());
      }
   }
}
