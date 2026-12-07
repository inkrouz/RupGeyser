package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.EntitySpectateHelper;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSetCameraPacket;

@Translator(
   packet = ClientboundSetCameraPacket.class
)
public class JavaSetCameraTranslator extends PacketTranslator<ClientboundSetCameraPacket> {
   public void translate(GeyserSession session, ClientboundSetCameraPacket packet) {
      Entity target = session.getEntityCache().getEntityByJavaId(packet.getCameraEntityId());
      if (target != null && target != session.getPlayerEntity()) {
         EntitySpectateHelper.start(session, target);
      } else {
         EntitySpectateHelper.stop(session);
      }
   }
}
