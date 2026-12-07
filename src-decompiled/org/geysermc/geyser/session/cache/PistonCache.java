package org.geysermc.geyser.session.cache;

import java.util.Map;
import java.util.Map.Entry;
import lombok.Generated;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.level.block.entity.PistonBlockEntity;

public class PistonCache {
   private final GeyserSession session;
   private final Map<Vector3i, PistonBlockEntity> pistons = new Object2ObjectOpenHashMap<>();
   private final Map<Vector3i, PistonBlockEntity> movingBlocksMap = new Object2ObjectOpenHashMap<>();
   private Vector3d playerDisplacement = Vector3d.ZERO;
   private Vector3f playerMotion = Vector3f.ZERO;
   private boolean playerCollided = false;
   private boolean playerSlimeCollision = false;
   private boolean playerAttachedToHoney = false;

   public PistonCache(GeyserSession session) {
      this.session = session;
   }

   public void tick() {
      this.resetPlayerMovement();
      if (!this.pistons.isEmpty()) {
         this.pistons.values().forEach(PistonBlockEntity::updateMovement);
         this.sendPlayerMovement();
         this.sendPlayerMotion();
         this.pistons.values().forEach(PistonBlockEntity::updateBlocks);
         this.pistons.entrySet().removeIf(entryx -> ((PistonBlockEntity)entryx.getValue()).canBeRemoved());
         if (this.pistons.isEmpty() && !this.movingBlocksMap.isEmpty()) {
            this.session.getGeyser().getLogger().error("The moving block map has de-synced!");

            for (Entry<Vector3i, PistonBlockEntity> entry : this.movingBlocksMap.entrySet()) {
               this.session
                  .getGeyser()
                  .getLogger()
                  .error("Moving Block at " + entry.getKey() + " was previously owned by the piston at " + entry.getValue().getPosition());
            }
         }
      }
   }

   private void resetPlayerMovement() {
      this.playerDisplacement = Vector3d.ZERO;
      this.playerMotion = Vector3f.ZERO;
      this.playerCollided = false;
      this.playerSlimeCollision = false;
      this.playerAttachedToHoney = false;
   }

   private void sendPlayerMovement() {
      if (!this.playerDisplacement.equals(Vector3d.ZERO) && this.playerMotion.equals(Vector3f.ZERO)) {
         SessionPlayerEntity playerEntity = this.session.getPlayerEntity();
         if (playerEntity.getVehicle() instanceof ClientVehicle clientVehicle && clientVehicle.shouldSimulateMovement()) {
            return;
         }

         boolean isOnGround = this.playerDisplacement.getY() > 0.0 || playerEntity.isOnGround();
         Vector3d position = this.session.getCollisionManager().getPlayerBoundingBox().getBottomCenter();
         playerEntity.moveAbsoluteRaw(position.toFloat(), playerEntity.getYaw(), playerEntity.getPitch(), playerEntity.getHeadYaw(), isOnGround, true);
      }
   }

   private void sendPlayerMotion() {
      if (!this.playerMotion.equals(Vector3f.ZERO)) {
         SessionPlayerEntity playerEntity = this.session.getPlayerEntity();
         Entity vehicle = playerEntity.getVehicle();
         if (vehicle instanceof ClientVehicle clientVehicle && clientVehicle.shouldSimulateMovement()) {
            vehicle.setMotion(this.playerMotion);
            return;
         }

         playerEntity.setMotion(this.playerMotion);
         SetEntityMotionPacket setEntityMotionPacket = new SetEntityMotionPacket();
         setEntityMotionPacket.setRuntimeEntityId(playerEntity.geyserId());
         setEntityMotionPacket.setMotion(this.playerMotion);
         this.session.sendUpstreamPacket(setEntityMotionPacket);
      }
   }

   public void displacePlayer(Vector3d displacement) {
      Vector3d var6;
      label12: {
         Vector3d totalDisplacement = this.playerDisplacement.add(displacement);
         var6 = totalDisplacement.max(-0.51, -0.51, -0.51).min(0.51, 0.51, 0.51);
         Vector3d delta = var6.sub(this.playerDisplacement);
         if (this.session.getPlayerEntity().getVehicle() instanceof ClientVehicle clientVehicle && clientVehicle.shouldSimulateMovement()) {
            delta = clientVehicle.getVehicleComponent().correctMovement(delta);
            clientVehicle.getVehicleComponent().moveRelative(delta);
            break label12;
         }

         delta = this.session.getCollisionManager().correctPlayerMovement(delta, true, false);
         this.session.getCollisionManager().getPlayerBoundingBox().translate(delta.getX(), delta.getY(), delta.getZ());
      }

      this.playerDisplacement = var6;
   }

   public double computeCollisionOffset(Vector3i blockPos, BoundingBox boundingBox, Axis axis, double offset) {
      PistonBlockEntity piston = this.movingBlocksMap.get(blockPos);
      return piston != null ? piston.computeCollisionOffset(blockPos, boundingBox, axis, offset) : offset;
   }

   public boolean checkCollision(Vector3i blockPos, BoundingBox boundingBox) {
      PistonBlockEntity piston = this.movingBlocksMap.get(blockPos);
      return piston != null ? piston.checkCollision(blockPos, boundingBox) : false;
   }

   public void clear() {
      this.pistons.clear();
      this.movingBlocksMap.clear();
   }

   @Generated
   public Map<Vector3i, PistonBlockEntity> getPistons() {
      return this.pistons;
   }

   @Generated
   public Map<Vector3i, PistonBlockEntity> getMovingBlocksMap() {
      return this.movingBlocksMap;
   }

   @Generated
   public Vector3d getPlayerDisplacement() {
      return this.playerDisplacement;
   }

   @Generated
   public Vector3f getPlayerMotion() {
      return this.playerMotion;
   }

   @Generated
   public boolean isPlayerCollided() {
      return this.playerCollided;
   }

   @Generated
   public boolean isPlayerSlimeCollision() {
      return this.playerSlimeCollision;
   }

   @Generated
   public boolean isPlayerAttachedToHoney() {
      return this.playerAttachedToHoney;
   }

   @Generated
   private GeyserSession getSession() {
      return this.session;
   }

   @Generated
   public void setPlayerMotion(final Vector3f playerMotion) {
      this.playerMotion = playerMotion;
   }

   @Generated
   public void setPlayerCollided(final boolean playerCollided) {
      this.playerCollided = playerCollided;
   }

   @Generated
   public void setPlayerSlimeCollision(final boolean playerSlimeCollision) {
      this.playerSlimeCollision = playerSlimeCollision;
   }

   @Generated
   public void setPlayerAttachedToHoney(final boolean playerAttachedToHoney) {
      this.playerAttachedToHoney = playerAttachedToHoney;
   }
}
