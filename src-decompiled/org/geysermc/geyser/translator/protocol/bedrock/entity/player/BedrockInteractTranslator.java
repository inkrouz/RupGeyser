package org.geysermc.geyser.translator.protocol.bedrock.entity.player;

import java.util.concurrent.TimeUnit;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData.Type;
import org.cloudburstmc.protocol.bedrock.packet.InteractPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.geysermc.geyser.entity.type.ChestBoatEntity;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.living.animal.horse.AbstractHorseEntity;
import org.geysermc.geyser.entity.type.living.animal.nautilus.AbstractNautilusEntity;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.PlayerState;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundAttackPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundInteractPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundPlayerCommandPacket;

@Translator(
   packet = InteractPacket.class
)
public class BedrockInteractTranslator extends PacketTranslator<InteractPacket> {
   public void translate(GeyserSession session, InteractPacket packet) {
      Entity entity;
      if (packet.getRuntimeEntityId() == session.getPlayerEntity().geyserId()) {
         entity = session.getPlayerEntity();
      } else {
         entity = session.getEntityCache().getEntityByGeyserId(packet.getRuntimeEntityId());
      }

      if (entity != null) {
         switch (packet.getAction()) {
            case INTERACT:
               if (!session.getPlayerInventory().getItemInHand().is(Items.SHIELD)) {
                  ServerboundInteractPacket interactPacket = new ServerboundInteractPacket(entity.getEntityId(), Vector3d.ZERO, session.isSneaking());
                  session.sendDownstreamGamePacket(interactPacket);
               }
               break;
            case DAMAGE:
               ServerboundAttackPacket attackPacket = new ServerboundAttackPacket(entity.getEntityId());
               session.sendDownstreamGamePacket(attackPacket);
               break;
            case LEAVE_VEHICLE:
               session.setSteeringLeft(false);
               session.setSteeringRight(false);
               Entity currentVehicle = session.getPlayerEntity().getVehicle();
               if (currentVehicle != null) {
                  session.setShouldSendSneak(true);
                  session.setMountVehicleScheduledFuture(
                     session.scheduleInEventLoop(
                        () -> {
                           if (session.getPlayerEntity().getVehicle() != null) {
                              long vehicleBedrockId = currentVehicle.geyserId();
                              if (session.getPlayerEntity().getVehicle().geyserId() == vehicleBedrockId) {
                                 SetEntityLinkPacket linkPacket = new SetEntityLinkPacket();
                                 linkPacket.setEntityLink(
                                    new EntityLinkData(vehicleBedrockId, session.getPlayerEntity().geyserId(), Type.PASSENGER, true, false, 0.0F)
                                 );
                                 session.sendUpstreamPacket(linkPacket);
                              }
                           }
                        },
                        1L,
                        TimeUnit.SECONDS
                     )
                  );
               }
               break;
            case MOUSEOVER:
               if (packet.getRuntimeEntityId() != 0L) {
                  Entity interactEntity = session.getEntityCache().getEntityByGeyserId(packet.getRuntimeEntityId());
                  session.setMouseoverEntity(interactEntity);
                  if (interactEntity == null) {
                     return;
                  }

                  interactEntity.updateInteractiveTag();
               } else if (session.getMouseoverEntity() != null) {
                  session.setMouseoverEntity(null);
                  session.getPlayerEntity().getMetadata().put(EntityDataTypes.INTERACT_TEXT, "");
                  session.getPlayerEntity().updateBedrockMetadata();
               }
               break;
            case OPEN_INVENTORY:
               if (session.getInventoryHolder() == null) {
                  Entity ridingEntity = session.getPlayerEntity().getVehicle();
                  if (!(ridingEntity instanceof AbstractHorseEntity)
                     && !(ridingEntity instanceof AbstractNautilusEntity)
                     && !(ridingEntity instanceof ChestBoatEntity)) {
                     InventoryUtils.openInventory(session.getPlayerInventoryHolder());
                  } else {
                     ServerboundPlayerCommandPacket openVehicleWindowPacket = new ServerboundPlayerCommandPacket(
                        session.getPlayerEntity().getEntityId(), PlayerState.OPEN_VEHICLE_INVENTORY
                     );
                     session.sendDownstreamGamePacket(openVehicleWindowPacket);
                  }
               }
         }
      }
   }
}
