package org.geysermc.geyser.entity.type;

import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.geysermc.erosion.util.BlockPositionIterator;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.level.block.BlockStateValues;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.level.physics.CollisionManager;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.util.BlockUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class FishingHookEntity extends ProjectileEntity {
   private boolean hooked = false;
   private boolean castByPlayer = false;
   private boolean inWater = false;
   private volatile boolean retrievedByClient = false;
   private final long bedrockOwnerId;
   private long bedrockTargetId;
   private final BoundingBox boundingBox = new BoundingBox(0.125, 0.125, 0.125, 0.25, 0.25, 0.25);

   public FishingHookEntity(EntitySpawnContext context, PlayerEntity owner) {
      super(context.headYaw(0.0F));
      this.setBoundingBoxHeight(128.0F);
      this.bedrockOwnerId = owner.geyserId();
      this.metadata.put(EntityDataTypes.OWNER_EID, this.bedrockOwnerId);
      if (owner == this.session.getPlayerEntity()) {
         this.session.setFishingHook(this);
         this.castByPlayer = true;
      }
   }

   @Override
   public void despawnEntity() {
      if (this.castByPlayer) {
         this.session.setFishingHook(null);
      }

      super.despawnEntity();
   }

   public void markRetrievedByClient() {
      if (this.castByPlayer) {
         this.retrievedByClient = true;
      }
   }

   private void respawnIfRetrievedByClient() {
      if (this.retrievedByClient) {
         this.retrievedByClient = false;
         this.geyserId = this.session.getEntityCache().reassignGeyserId(this);
         this.metadata.put(EntityDataTypes.HEIGHT, this.getBoundingBoxHeight());
         this.metadata.put(EntityDataTypes.OWNER_EID, this.bedrockOwnerId);
         if (this.hooked) {
            this.metadata.put(EntityDataTypes.TARGET_EID, this.bedrockTargetId);
         }

         this.spawnEntity();
      }
   }

   @Override
   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      super.moveRelativeRaw(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
      this.respawnIfRetrievedByClient();
   }

   @Override
   public void moveAbsoluteRaw(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      super.moveAbsoluteRaw(position, yaw, pitch, headYaw, isOnGround, teleported);
      this.respawnIfRetrievedByClient();
   }

   public void setHookedEntity(IntEntityMetadata entityMetadata) {
      int hookedEntityId = entityMetadata.getPrimitiveValue() - 1;
      Entity entity = this.session.getEntityCache().getEntityByJavaId(hookedEntityId);
      if (entity != null) {
         this.bedrockTargetId = entity.geyserId();
         this.metadata.put(EntityDataTypes.TARGET_EID, this.bedrockTargetId);
         this.hooked = true;
      } else {
         this.hooked = false;
      }
   }

   @Override
   protected void moveAbsoluteImmediate(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      this.boundingBox.setMiddleX((double)position.getX());
      this.boundingBox.setMiddleY((double)position.getY() + this.boundingBox.getSizeY() / 2.0);
      this.boundingBox.setMiddleZ((double)position.getZ());
      boolean touchingWater = false;
      boolean collided = false;

      for (BlockPositionIterator iter = CollisionManager.collidableBlocksIterator(this.session, this.boundingBox); iter.hasNext(); iter.next()) {
         int blockID = this.session.getGeyser().getWorldManager().getBlockAt(this.session, iter.getX(), iter.getY(), iter.getZ());
         BlockCollision blockCollision = BlockUtils.getCollision(blockID);
         if (blockCollision != null && blockCollision.checkIntersection((double)iter.getX(), (double)iter.getY(), (double)iter.getZ(), this.boundingBox)) {
            collided = true;
         }

         double waterHeight = BlockStateValues.getWaterHeight(blockID);
         if (waterHeight != -1.0 && (double)position.getY() <= (double)iter.getY() + waterHeight) {
            touchingWater = true;
         }
      }

      if (!this.inWater && touchingWater) {
         this.sendSplashSound(this.session);
      }

      this.inWater = touchingWater;
      if (!collided) {
         super.moveAbsoluteImmediate(position, yaw, pitch, headYaw, isOnGround, teleported);
      } else {
         super.moveAbsoluteImmediate(this.position, yaw, pitch, headYaw, true, true);
      }
   }

   private void sendSplashSound(GeyserSession session) {
      if (!this.silent) {
         float volume = (float)(
            0.2F
               * Math.sqrt(
                  0.2 * (double)(this.motion.getX() * this.motion.getX() + this.motion.getZ() * this.motion.getZ())
                     + (double)(this.motion.getY() * this.motion.getY())
               )
         );
         if (volume > 1.0F) {
            volume = 1.0F;
         }

         PlaySoundPacket playSoundPacket = new PlaySoundPacket();
         playSoundPacket.setSound("random.splash");
         playSoundPacket.setPosition(this.bedrockPosition());
         playSoundPacket.setVolume(volume);
         playSoundPacket.setPitch(1.0F + ThreadLocalRandom.current().nextFloat() * 0.3F);
         session.sendUpstreamPacket(playSoundPacket);
      }
   }

   @Override
   public void tick() {
      if (!this.removedInVoid() && this.vehicle == null) {
         if (!this.hooked && (this.isInAir() || this.isInWater()) && !this.isOnGround()) {
            float gravity = this.getGravity();
            this.motion = this.motion.down(gravity);
            this.moveAbsoluteImmediate(this.position.add(this.motion), this.getYaw(), this.getPitch(), this.getHeadYaw(), this.isOnGround(), false);
            float drag = this.getDrag();
            this.motion = this.motion.mul(drag);
         } else {
            this.motion = Vector3f.ZERO;
         }
      }
   }

   @Override
   protected float getGravity() {
      return !this.isInWater() && !this.isOnGround() ? 0.03F : 0.0F;
   }

   protected boolean isInAir() {
      int block = this.session.getGeyser().getWorldManager().getBlockAt(this.session, this.position.toInt());
      return block == 0;
   }

   @Override
   protected float getDrag() {
      return 0.92F;
   }

   @Generated
   public long getBedrockOwnerId() {
      return this.bedrockOwnerId;
   }

   @Generated
   public long getBedrockTargetId() {
      return this.bedrockTargetId;
   }
}
