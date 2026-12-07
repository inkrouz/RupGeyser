package org.geysermc.geyser.translator.protocol.java.entity;

import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundEntityPositionSyncPacket;

@Translator(
   packet = ClientboundEntityPositionSyncPacket.class
)
public class JavaEntityPositionSyncTranslator extends PacketTranslator<ClientboundEntityPositionSyncPacket> {
   public void translate(GeyserSession session, ClientboundEntityPositionSyncPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getId());
      if (entity != null) {
         Vector3d pos = packet.getPosition();
         Vector3f target = pos.toFloat();
         boolean teleported = entity.position().distanceSquared(target) > 4096.0F;
         if (entity instanceof ClientVehicle clientVehicle) {
            if (clientVehicle.shouldSimulateMovement()) {
               return;
            }

            clientVehicle.getVehicleComponent().moveAbsolute(pos.getX(), pos.getY(), pos.getZ());
         }

         entity.moveAbsolute(target, packet.getYRot(), packet.getXRot(), packet.getYRot(), packet.isOnGround(), teleported);
      }
   }
}
