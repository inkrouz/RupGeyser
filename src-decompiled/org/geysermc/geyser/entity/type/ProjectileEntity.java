package org.geysermc.geyser.entity.type;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket.Flag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.level.block.BlockStateValues;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;

public class ProjectileEntity extends Entity implements Tickable {
   protected Vector3f lastJavaPosition = this.position;

   public ProjectileEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void tick() {
      if (!this.removedInVoid() && this.vehicle == null) {
         this.moveAbsoluteImmediate(this.position.add(this.motion), this.getYaw(), this.getPitch(), this.getHeadYaw(), this.isOnGround(), false);
         float drag = this.getDrag();
         float gravity = this.getGravity();
         this.setMotion(this.motion.mul(drag).down(gravity));
      }
   }

   protected void moveAbsoluteImmediate(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      MoveEntityDeltaPacket moveEntityDeltaPacket = new MoveEntityDeltaPacket();
      moveEntityDeltaPacket.setRuntimeEntityId(this.geyserId);
      if (isOnGround) {
         moveEntityDeltaPacket.getFlags().add(Flag.ON_GROUND);
      }

      this.setOnGround(isOnGround);
      if (teleported) {
         moveEntityDeltaPacket.getFlags().add(Flag.TELEPORTING);
         moveEntityDeltaPacket.setForceMove(true);
      }

      Vector3f oldBedrockPos = this.bedrockPosition();
      this.setPosition(position);
      Vector3f bedrockPosition = this.bedrockPosition();
      if (oldBedrockPos.getX() != bedrockPosition.getX()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_X);
         moveEntityDeltaPacket.setX(bedrockPosition.getX());
      }

      if (oldBedrockPos.getY() != bedrockPosition.getY()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_Y);
         moveEntityDeltaPacket.setY(bedrockPosition.getY());
      }

      if (oldBedrockPos.getZ() != bedrockPosition.getZ()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_Z);
         moveEntityDeltaPacket.setZ(bedrockPosition.getZ());
      }

      if (this.yaw != yaw) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_YAW);
         this.setYaw(yaw);
         moveEntityDeltaPacket.setYaw(this.getYaw());
      }

      if (this.pitch != pitch) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_PITCH);
         this.setPitch(pitch);
         moveEntityDeltaPacket.setPitch(this.getPitch());
      }

      if (this.headYaw != headYaw) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_HEAD_YAW);
         this.setHeadYaw(headYaw);
         moveEntityDeltaPacket.setHeadYaw(this.getHeadYaw());
      }

      if (!moveEntityDeltaPacket.getFlags().isEmpty()) {
         this.session.getQueuedImmediatelyPackets().add(moveEntityDeltaPacket);
      }
   }

   protected float getGravity() {
      if (this.getFlag(EntityFlag.HAS_GRAVITY)) {
         switch (this.getEntityType()) {
            case LINGERING_POTION:
            case SPLASH_POTION:
               return 0.05F;
            case EXPERIENCE_BOTTLE:
               return 0.07F;
            case FIREBALL:
            case SHULKER_BULLET:
               return 0.0F;
            case SNOWBALL:
            case EGG:
            case ENDER_PEARL:
               return 0.03F;
            case LLAMA_SPIT:
               return 0.06F;
         }
      }

      return 0.0F;
   }

   protected float getDrag() {
      if (this.isInWater()) {
         return 0.8F;
      } else {
         switch (this.getEntityType()) {
            case LINGERING_POTION:
            case SPLASH_POTION:
            case EXPERIENCE_BOTTLE:
            case SNOWBALL:
            case EGG:
            case ENDER_PEARL:
            case LLAMA_SPIT:
               return 0.99F;
            case FIREBALL:
            case SMALL_FIREBALL:
            case DRAGON_FIREBALL:
               return 0.95F;
            case SHULKER_BULLET:
               return 1.0F;
            default:
               return 1.0F;
         }
      }
   }

   protected boolean isInWater() {
      int block = this.session.getGeyser().getWorldManager().getBlockAt(this.session, this.position.toInt());
      return BlockStateValues.getWaterLevel(block) != -1;
   }

   @Override
   public void despawnEntity() {
      if (this.javaDefinition.is(EntityType.ENDER_PEARL)) {
         LevelEventPacket particlePacket = new LevelEventPacket();
         particlePacket.setType(LevelEvent.PARTICLE_TELEPORT);
         particlePacket.setPosition(this.bedrockPosition());
         this.session.sendUpstreamPacket(particlePacket);
      }

      super.despawnEntity();
   }

   @Override
   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      this.moveAbsoluteImmediate(this.lastJavaPosition.add(relX, relY, relZ), yaw, pitch, headYaw, isOnGround, false);
      this.lastJavaPosition = this.position;
   }

   @Override
   public void moveAbsoluteRaw(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      this.moveAbsoluteImmediate(position, yaw, pitch, headYaw, isOnGround, teleported);
      this.lastJavaPosition = position;
   }

   public boolean removedInVoid() {
      if (this.position.getY() < (float)(this.session.getDimensionType().minY() - 64)) {
         this.session.getEntityCache().removeEntity(this);
         return true;
      } else {
         return false;
      }
   }
}
