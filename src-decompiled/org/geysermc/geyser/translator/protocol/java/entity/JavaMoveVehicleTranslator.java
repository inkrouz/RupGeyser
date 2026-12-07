package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundMoveVehiclePacket;

@Translator(
   packet = ClientboundMoveVehiclePacket.class
)
public class JavaMoveVehicleTranslator extends PacketTranslator<ClientboundMoveVehiclePacket> {
   public void translate(GeyserSession session, ClientboundMoveVehiclePacket packet) {
      Entity entity = session.getPlayerEntity().getVehicle();
      if (entity != null) {
         if (entity instanceof ClientVehicle clientVehicle) {
            clientVehicle.getVehicleComponent().moveAbsolute(packet.getPosition());
         }

         entity.moveAbsolute(packet.getPosition().toFloat(), packet.getYRot(), packet.getXRot(), false, true);
      }
   }
}
