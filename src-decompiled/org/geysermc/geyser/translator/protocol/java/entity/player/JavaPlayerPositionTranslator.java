package org.geysermc.geyser.translator.protocol.java.entity.player;

import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.packet.ChunkRadiusUpdatedPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket.Mode;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket.State;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.TeleportCache;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.ChunkUtils;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.PositionElement;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerPositionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundAcceptTeleportationPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosRotPacket;

@Translator(
   packet = ClientboundPlayerPositionPacket.class
)
public class JavaPlayerPositionTranslator extends PacketTranslator<ClientboundPlayerPositionPacket> {
   public void translate(GeyserSession session, ClientboundPlayerPositionPacket packet) {
      if (session.isLoggedIn()) {
         SessionPlayerEntity entity = session.getPlayerEntity();
         if (entity.getVehicle() != null) {
            this.acceptTeleport(session, entity.position().toDouble(), entity.getJavaYaw(), entity.getPitch(), packet.getId());
         } else {
            Vector3d position = packet.getPosition()
               .add(
                  packet.getRelatives().contains(PositionElement.X) ? entity.position().getX() : 0.0F,
                  packet.getRelatives().contains(PositionElement.Y) ? entity.position().getY() : 0.0F,
                  packet.getRelatives().contains(PositionElement.Z) ? entity.position().getZ() : 0.0F
               );
            float newPitch = MathUtils.clamp(
               packet.getXRot() + (packet.getRelatives().contains(PositionElement.X_ROT) ? entity.getPitch() : 0.0F), -90.0F, 90.0F
            );
            float newYaw = packet.getYRot() + (packet.getRelatives().contains(PositionElement.Y_ROT) ? entity.getYaw() : 0.0F);
            int teleportId = packet.getId();
            this.acceptTeleport(session, position, newYaw, newPitch, teleportId);
            if (!session.isSpawned()) {
               entity.setPosition(position.toFloat());
               entity.setYaw(packet.getYRot());
               entity.setPitch(packet.getXRot());
               entity.setHeadYaw(packet.getYRot());
               RespawnPacket respawnPacket = new RespawnPacket();
               respawnPacket.setRuntimeEntityId(0L);
               respawnPacket.setPosition(entity.bedrockPosition());
               respawnPacket.setState(State.SERVER_READY);
               session.sendUpstreamPacket(respawnPacket);
               entity.updateBedrockMetadata();
               MovePlayerPacket movePlayerPacket = new MovePlayerPacket();
               movePlayerPacket.setRuntimeEntityId(entity.geyserId());
               movePlayerPacket.setPosition(entity.bedrockPosition());
               movePlayerPacket.setRotation(entity.bedrockRotation());
               movePlayerPacket.setMode(Mode.RESPAWN);
               session.sendUpstreamPacket(movePlayerPacket);
               entity.updateOwnRotation(entity.getYaw(), entity.getPitch(), entity.getHeadYaw());
               session.setSpawned(true);
               Vector3f entityPosition = entity.position();
               session.setUnconfirmedTeleport(new TeleportCache(session, entityPosition, packet.getXRot(), packet.getYRot(), packet.getId()));
               if (session.getServerRenderDistance() > 32 && !session.isEmulatePost1_13Logic()) {
                  ChunkRadiusUpdatedPacket chunkRadiusUpdatedPacket = new ChunkRadiusUpdatedPacket();
                  chunkRadiusUpdatedPacket.setRadius(session.getServerRenderDistance());
                  session.sendUpstreamPacket(chunkRadiusUpdatedPacket);
                  session.setLastChunkPosition(null);
               }

               ChunkUtils.updateChunkPosition(session, entityPosition.toInt());
               if (session.getGeyser().config().debugMode()) {
                  session.getGeyser().getLogger().debug("Spawned player at " + packet.getPosition());
               }
            } else {
               Vector3f lastPlayerPosition = entity.position();
               session.getGeyser().getLogger().debug("Teleport (" + teleportId + ") from " + lastPlayerPosition);
               float lastPlayerPitch = entity.getPitch();
               float lastPlayerYaw = entity.getYaw();
               Vector3f teleportDestination = position.toFloat();
               Vector3f deltaMovement = packet.getDeltaMovement()
                  .toFloat()
                  .add(
                     packet.getRelatives().contains(PositionElement.DELTA_X) ? entity.getMotion().getX() : 0.0F,
                     packet.getRelatives().contains(PositionElement.DELTA_Y) ? entity.getMotion().getY() : 0.0F,
                     packet.getRelatives().contains(PositionElement.DELTA_Z) ? entity.getMotion().getZ() : 0.0F
                  );
               if (packet.getRelatives().contains(PositionElement.ROTATE_DELTA)) {
                  deltaMovement = MathUtils.xYRot(
                     deltaMovement, (float)Math.toRadians((double)(lastPlayerPitch - newPitch)), (float)Math.toRadians((double)(lastPlayerYaw - newYaw))
                  );
               }

               TeleportCache.TeleportType type = deltaMovement.distanceSquared(Vector3f.ZERO) > 1.0E-8F
                  ? TeleportCache.TeleportType.KEEP_VELOCITY
                  : TeleportCache.TeleportType.NORMAL;
               session.setUnconfirmedTeleport(new TeleportCache(session, teleportDestination, deltaMovement, newPitch, newYaw, teleportId, type));
               entity.moveAbsolute(teleportDestination, newYaw, newPitch, false, true);
               if ((double)lastPlayerPosition.distanceSquared(teleportDestination) < 0.001
                  && Math.abs(newPitch - lastPlayerPitch) < 5.0F
                  && Math.abs(newYaw - lastPlayerYaw) < 5.0F) {
                  session.setUnconfirmedTeleport(null);
               }

               if (type == TeleportCache.TeleportType.KEEP_VELOCITY) {
                  entity.setMotion(deltaMovement);
                  SetEntityMotionPacket entityMotionPacket = new SetEntityMotionPacket();
                  entityMotionPacket.setRuntimeEntityId(entity.geyserId());
                  entityMotionPacket.setMotion(entity.getMotion());
                  session.sendUpstreamPacket(entityMotionPacket);
               }

               session.getGeyser().getLogger().debug("to " + entity.position());
            }
         }
      }
   }

   private void acceptTeleport(GeyserSession session, Vector3d position, float yaw, float pitch, int id) {
      ServerboundAcceptTeleportationPacket teleportConfirmPacket = new ServerboundAcceptTeleportationPacket(id);
      session.sendDownstreamGamePacket(teleportConfirmPacket);
      ServerboundMovePlayerPosRotPacket positionPacket = new ServerboundMovePlayerPosRotPacket(
         false, false, position.getX(), position.getY(), position.getZ(), yaw, pitch
      );
      session.sendDownstreamGamePacket(positionPacket);
   }
}
