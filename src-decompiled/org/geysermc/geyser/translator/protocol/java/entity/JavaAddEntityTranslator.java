package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.entity.EntityTypeDefinition;
import org.geysermc.geyser.entity.GeyserEntityType;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.FallingBlockEntity;
import org.geysermc.geyser.entity.type.FishingHookEntity;
import org.geysermc.geyser.entity.type.HangingEntity;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.skin.SkinManager;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.EnvironmentUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.FallingBlockData;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.ProjectileData;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.WardenData;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundAddEntityPacket;

@Translator(
   packet = ClientboundAddEntityPacket.class
)
public class JavaAddEntityTranslator extends PacketTranslator<ClientboundAddEntityPacket> {
   private static final boolean SHOW_PLAYER_LIST_LOGS = Boolean.parseBoolean(System.getProperty("Geyser.ShowPlayerListLogs", "true"));

   public void translate(GeyserSession session, ClientboundAddEntityPacket packet) {
      GeyserEntityType type = GeyserEntityType.of(packet.getType());
      if (type.isUnregistered()) {
         session.getGeyser().getLogger().warning("Received unregistered entity type " + type + " in add entity packet");
      } else {
         EntityTypeDefinition<?> definition = Registries.JAVA_ENTITY_TYPES.get(type);
         if (definition == null) {
            session.getGeyser().getLogger().debug("Could not find an entity definition for add entity packet " + packet);
         } else {
            Integer removedPlayerVehicleId = session.getPlayerEntity().getRemovedPlayerVehicleId();
            if (removedPlayerVehicleId != null && removedPlayerVehicleId == packet.getEntityId()) {
               session.getPlayerEntity().setRemovedPlayerVehicleId(null);
            }

            EntitySpawnContext context = EntitySpawnContext.fromPacket(session, definition, packet);
            if (type.is(EntityType.PLAYER)) {
               PlayerEntity entity;
               if (packet.getUuid().equals(session.getPlayerEntity().uuid())) {
                  entity = new PlayerEntity(context, session.getPlayerEntity().getUsername(), session.getPlayerEntity().getTextures());
               } else {
                  entity = session.getEntityCache().getPlayerEntity(packet.getUuid());
                  if (entity == null) {
                     if (SHOW_PLAYER_LIST_LOGS) {
                        GeyserImpl.getInstance().getLogger().error(GeyserLocale.getLocaleStringLog("geyser.entity.player.failed_list", packet.getUuid()));
                     }

                     return;
                  }

                  entity.setEntityId(packet.getEntityId());
                  entity.setPosition(context.position());
                  entity.setYaw(packet.getYaw());
                  entity.setPitch(packet.getPitch());
                  entity.setHeadYaw(packet.getHeadYaw());
                  entity.setMotion(packet.getMovement().toFloat());
               }

               entity.sendPlayer();
               if (!EnvironmentUtils.IS_UNIT_TESTING) {
                  SkinManager.requestAndHandleSkinAndCape(entity, session, null);
               }
            } else if (!context.callServerSpawnEvent()) {
               GeyserImpl.getInstance().getLogger().debug(session, "Cancelled entity spawn (%s) at (%s)", type.identifier(), context.position());
            } else {
               Entity entityx;
               if (type.is(EntityType.FALLING_BLOCK)) {
                  entityx = new FallingBlockEntity(context, ((FallingBlockData)packet.getData()).getId());
               } else if (type.is(EntityType.FISHING_BOBBER)) {
                  int ownerEntityId = ((ProjectileData)packet.getData()).getOwnerId();
                  Entity owner = session.getEntityCache().getEntityByJavaId(ownerEntityId);
                  if (!(owner instanceof PlayerEntity)) {
                     return;
                  }

                  entityx = new FishingHookEntity(context, (PlayerEntity)owner);
               } else {
                  entityx = definition.factory().create(context);
                  if (entityx instanceof HangingEntity hanging) {
                     hanging.setDirection((Direction)packet.getData());
                  }
               }

               if (type.is(EntityType.WARDEN)) {
                  WardenData wardenData = (WardenData)packet.getData();
                  if (wardenData.isEmerging()) {
                     entityx.setPose(Pose.EMERGING);
                  }
               }

               if (context.consumers() != null) {
                  context.consumers().forEach(consumer -> consumer.accept(entity));
               }

               session.getEntityCache().spawnEntity(entityx);
            }
         }
      }
   }
}
