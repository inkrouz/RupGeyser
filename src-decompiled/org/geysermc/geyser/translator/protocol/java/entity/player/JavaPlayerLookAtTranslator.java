package org.geysermc.geyser.translator.protocol.java.entity.player;

import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerLookAtPacket;

@Translator(
   packet = ClientboundPlayerLookAtPacket.class
)
public class JavaPlayerLookAtTranslator extends PacketTranslator<ClientboundPlayerLookAtPacket> {
   public void translate(GeyserSession session, ClientboundPlayerLookAtPacket packet) {
      Vector3f targetPosition = this.targetPosition(session, packet);

      Vector3f originPosition = switch (packet.getOrigin()) {
         case FEET -> session.getPlayerEntity().position();
         case EYES -> session.getPlayerEntity().position().add(0.0F, session.getPlayerEntity().getBoundingBoxHeight(), 0.0F);
      };
      float xDelta = targetPosition.getX() - originPosition.getX();
      float yDelta = targetPosition.getY() - originPosition.getY();
      float zDelta = targetPosition.getZ() - originPosition.getZ();
      double sqrt = Math.sqrt((double)(xDelta * xDelta + zDelta * zDelta));
      float pitch = MathUtils.wrapDegrees(-Math.toDegrees(Math.atan2((double)yDelta, sqrt)));
      float yaw = MathUtils.wrapDegrees(Math.toDegrees(Math.atan2((double)zDelta, (double)xDelta)) - 90.0);
      session.getPlayerEntity().updateOwnRotation(yaw, pitch, yaw);
   }

   public Vector3f targetPosition(GeyserSession session, ClientboundPlayerLookAtPacket packet) {
      if (packet.getTargetEntityOrigin() != null) {
         int entityId = packet.getTargetEntityId();
         Entity target = session.getEntityCache().getEntityByJavaId(entityId);
         if (target != null) {
            return switch (packet.getTargetEntityOrigin()) {
               case FEET -> target.position();
               case EYES -> target.position().add(0.0F, target.getBoundingBoxHeight(), 0.0F);
            };
         }
      }

      return Vector3f.from(packet.getX(), packet.getY(), packet.getZ());
   }
}
