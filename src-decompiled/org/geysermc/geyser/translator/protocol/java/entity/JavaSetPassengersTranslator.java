package org.geysermc.geyser.translator.protocol.java.entity;

import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData.Type;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.geysermc.geyser.api.entity.type.GeyserEntity;
import org.geysermc.geyser.api.event.java.ServerUpdateEntityPassengersEvent;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundSetPassengersPacket;

@Translator(
   packet = ClientboundSetPassengersPacket.class
)
public class JavaSetPassengersTranslator extends PacketTranslator<ClientboundSetPassengersPacket> {
   public void translate(GeyserSession session, ClientboundSetPassengersPacket packet) {
      final Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         List<Entity> newPassengers = new ArrayList<>();
         int[] passengerIds = packet.getPassengerIds();

         for (int i = 0; i < passengerIds.length; i++) {
            int passengerId = passengerIds[i];
            final Entity passenger = session.getEntityCache().getEntityByJavaId(passengerId);
            if (passenger == session.getPlayerEntity()) {
               session.getPlayerEntity().setVehicle(entity);
               session.confirmTeleport(passenger.position());
               if (entity instanceof ClientVehicle clientVehicle) {
                  clientVehicle.getVehicleComponent().onMount();
               }
            }

            if (passenger != null) {
               boolean rider = packet.getPassengerIds()[0] == passengerId;
               Type type = rider ? Type.RIDER : Type.PASSENGER;
               SetEntityLinkPacket linkPacket = new SetEntityLinkPacket();
               linkPacket.setEntityLink(new EntityLinkData(entity.geyserId(), passenger.geyserId(), type, false, false, 0.0F));
               session.sendUpstreamPacket(linkPacket);
               newPassengers.add(passenger);
               passenger.setVehicle(entity);
               EntityUtils.updateRiderRotationLock(passenger, entity, true);
               EntityUtils.updateMountOffset(passenger, entity, rider, true, i, packet.getPassengerIds().length);
               passenger.updateBedrockMetadata();
               passenger.setMotion(Vector3f.ZERO);
               session.getGeyser().eventBus().fire(new ServerUpdateEntityPassengersEvent.Mount(session) {
                  @NonNull
                  @Override
                  public GeyserEntity addedPassenger() {
                     return passenger;
                  }

                  @NonNull
                  @Override
                  public GeyserEntity vehicle() {
                     return entity;
                  }
               });
            }
         }

         List<Entity> passengers = entity.getPassengers();

         for (int i = 0; i < passengers.size(); i++) {
            final Entity passengerx = passengers.get(i);
            if (passengerx != null && !newPassengers.contains(passengerx)) {
               SetEntityLinkPacket linkPacket = new SetEntityLinkPacket();
               linkPacket.setEntityLink(new EntityLinkData(entity.geyserId(), passengerx.geyserId(), Type.REMOVE, false, false, 0.0F));
               session.sendUpstreamPacket(linkPacket);
               passengerx.setVehicle(null);
               EntityUtils.updateRiderRotationLock(passengerx, entity, false);
               EntityUtils.updateMountOffset(passengerx, entity, false, false, i, packet.getPassengerIds().length);
               passengerx.updateBedrockMetadata();
               if (passengerx == session.getPlayerEntity()) {
                  session.getPlayerEntity().setRemovedPlayerVehicleId(null);
                  if (session.getMountVehicleScheduledFuture() != null) {
                     session.getMountVehicleScheduledFuture().cancel(false);
                     session.setShouldSendSneak(false);
                  }

                  session.setSteeringLeft(false);
                  session.setSteeringRight(false);
                  if (entity instanceof ClientVehicle clientVehicle) {
                     clientVehicle.getVehicleComponent().onDismount();
                  }
               }

               session.getGeyser().eventBus().fire(new ServerUpdateEntityPassengersEvent.Dismount(session) {
                  @NonNull
                  @Override
                  public GeyserEntity removedPassenger() {
                     return passenger;
                  }

                  @NonNull
                  @Override
                  public GeyserEntity vehicle() {
                     return entity;
                  }
               });
            }
         }

         entity.setPassengers(newPassengers);
         switch (entity.getEntityType()) {
            case HORSE:
            case SKELETON_HORSE:
            case DONKEY:
            case MULE:
            case RAVAGER:
               entity.getMetadata().put(EntityDataTypes.SEAT_ROTATION_OFFSET_DEGREES, 181.0F);
               entity.updateBedrockMetadata();
         }
      }
   }
}
