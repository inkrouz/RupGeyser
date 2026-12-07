package org.geysermc.geyser.session.cache;

import java.awt.Color;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.math.GenericMath;
import org.cloudburstmc.math.vector.Vector2d;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.session.GeyserSession;

public class WorldBorder {
   private static final double DEFAULT_WORLD_BORDER_SIZE = 5.999997E7F;
   private static final Color DEFAULT_WORLD_BORDER_COLOR = new Color(32, 160, 255);
   private static final Color SHRINKING_WORLD_BORDER_COLOR = new Color(255, 48, 48);
   private static final Color GROWING_WORLD_BORDER_COLOR = new Color(64, 255, 128);
   private static final int WORLD_BORDER_COLLISION_RANGE = 30;
   private static final int BORDER_COLLISION_Y_DISTANCE = 10;
   @NonNull
   private Vector2d center = Vector2d.ZERO;
   private long lerpProgress;
   private long lerpDuration;
   private double size = 5.999997E7F;
   private double to = 5.999997E7F;
   private double from = 5.999997E7F;
   private int warningBlocks = 5;
   private int warningDelay = 15;
   private int absoluteMaxSize = 29999984;
   private boolean resizing;
   private double minX = 0.0;
   private double minZ = 0.0;
   private double maxX = 0.0;
   private double maxZ = 0.0;
   private double warningMaxX = 0.0;
   private double warningMaxZ = 0.0;
   private double warningMinX = 0.0;
   private double warningMinZ = 0.0;
   private Color currentWorldBorderColor = DEFAULT_WORLD_BORDER_COLOR;
   private int currentWallTick;
   private final GeyserSession session;
   private Entity xCollisionEntity;
   private Entity zCollisionEntity;
   private static final int CLOSE_TO_BORDER = 5;

   public WorldBorder(GeyserSession session) {
      this.session = session;
      this.update();
   }

   public boolean isInsideBorderBoundaries() {
      return this.isInsideBorderBoundaries(this.session.getPlayerEntity().position());
   }

   public boolean isInsideBorderBoundaries(Vector3f position) {
      return (double)position.getX() > this.minX
         && (double)position.getX() < this.maxX
         && (double)position.getZ() > this.minZ
         && (double)position.getZ() < this.maxZ;
   }

   private double getDistanceToBorder(final double x, final double z) {
      double fromNorth = z - this.minZ;
      double fromSouth = this.maxZ - z;
      double fromWest = x - this.minX;
      double fromEast = this.maxX - x;
      double min = Math.min(fromWest, fromEast);
      min = Math.min(min, fromNorth);
      return Math.min(min, fromSouth);
   }

   private boolean isWithinBounds(final double x, final double z, final double margin) {
      return x >= this.minX - margin && x < this.maxX + margin && z >= this.minZ - margin && z < this.maxZ + margin;
   }

   public boolean isInsideBorderZone() {
      SessionPlayerEntity player = this.session.getPlayerEntity();
      double bbMax = Math.max((double)Math.max(player.getBoundingBoxWidth(), player.getBoundingBoxHeight()), 1.0);
      return this.getDistanceToBorder((double)player.position().getX(), (double)player.position().getZ()) < bbMax * 2.0
         && this.isWithinBounds((double)player.position().getX(), (double)player.position().getZ(), bbMax);
   }

   public boolean isCloseToBorderBoundaries() {
      Vector3f position = this.session.getPlayerEntity().position();
      return !((double)position.getX() > this.minX + 5.0)
         || !((double)position.getX() < this.maxX - 5.0)
         || !((double)position.getZ() > this.minZ + 5.0)
         || !((double)position.getZ() < this.maxZ - 5.0);
   }

   public boolean isWithinWarningBoundaries() {
      Vector3f entityPosition = this.session.getPlayerEntity().position();
      return (double)entityPosition.getX() > this.warningMinX
         && (double)entityPosition.getX() < this.warningMaxX
         && (double)entityPosition.getZ() > this.warningMinZ
         && (double)entityPosition.getZ() < this.warningMaxZ;
   }

   public boolean isPassingIntoBorderBoundaries(Vector3f newEntityPosition) {
      int entityX = GenericMath.floor(newEntityPosition.getX());
      int entityZ = GenericMath.floor(newEntityPosition.getZ());
      Vector3f currentEntityPosition = this.session.getPlayerEntity().position();
      return entityX == (int)this.minX && currentEntityPosition.getX() > newEntityPosition.getX()
         || entityX == (int)this.maxX && currentEntityPosition.getX() < newEntityPosition.getX()
         || entityZ == (int)this.minZ && currentEntityPosition.getZ() > newEntityPosition.getZ()
         || entityZ == (int)this.maxZ && currentEntityPosition.getZ() < newEntityPosition.getZ();
   }

   public Vector3d correctMovement(BoundingBox boundingBox, Vector3d movement) {
      double correctedX;
      if (movement.getX() < 0.0) {
         correctedX = -this.limitMovement(-movement.getX(), boundingBox.getMin(Axis.X) - (double)GenericMath.floor(this.minX));
      } else {
         correctedX = this.limitMovement(movement.getX(), (double)GenericMath.ceil(this.maxX) - boundingBox.getMax(Axis.X));
      }

      if (Double.isNaN(correctedX)) {
         return movement;
      } else {
         double correctedZ;
         if (movement.getZ() < 0.0) {
            correctedZ = -this.limitMovement(-movement.getZ(), boundingBox.getMin(Axis.Z) - (double)GenericMath.floor(this.minZ));
         } else {
            correctedZ = this.limitMovement(movement.getZ(), (double)GenericMath.ceil(this.maxZ) - boundingBox.getMax(Axis.Z));
         }

         return Double.isNaN(correctedZ) ? movement : Vector3d.from(correctedX, movement.getY(), correctedZ);
      }
   }

   private double limitMovement(double movement, double limit) {
      if (limit < 0.0) {
         return Double.NaN;
      } else {
         return limit < 1.0E-5 ? 0.0 : Math.min(movement, limit);
      }
   }

   public void update() {
      double radius = this.size / 2.0;
      if (this.resizing) {
         if (this.size > this.to) {
            this.currentWorldBorderColor = SHRINKING_WORLD_BORDER_COLOR;
         } else {
            this.currentWorldBorderColor = GROWING_WORLD_BORDER_COLOR;
         }
      } else {
         this.currentWorldBorderColor = DEFAULT_WORLD_BORDER_COLOR;
      }

      double absoluteMinSize = (double)(-this.absoluteMaxSize);
      this.minX = GenericMath.clamp(this.center.getX() - radius, absoluteMinSize, (double)this.absoluteMaxSize);
      this.minZ = GenericMath.clamp(this.center.getY() - radius, absoluteMinSize, (double)this.absoluteMaxSize);
      this.maxX = GenericMath.clamp(this.center.getX() + radius, absoluteMinSize, (double)this.absoluteMaxSize);
      this.maxZ = GenericMath.clamp(this.center.getY() + radius, absoluteMinSize, (double)this.absoluteMaxSize);
      this.warningMinX = this.minX + (double)this.warningBlocks;
      this.warningMinZ = this.minZ + (double)this.warningBlocks;
      this.warningMaxX = this.maxX - (double)this.warningBlocks;
      this.warningMaxZ = this.maxZ - (double)this.warningBlocks;
   }

   public void tick() {
      if (this.resizing) {
         this.lerpProgress++;
         this.size = this.calculateSize();
         if (this.lerpProgress >= this.lerpDuration) {
            this.stopResize(this.to);
         } else {
            this.resizing = true;
         }

         this.update();
      }
   }

   public void createStatic(double size) {
      this.stopResize(size);
      this.size = size;
      this.update();
   }

   public void stopResize(double newSize) {
      this.resizing = false;
      this.lerpProgress = 0L;
      this.lerpDuration = 0L;
      this.from = newSize;
      this.to = newSize;
   }

   public void createMoving(double from, double to, long lerpDuration) {
      this.size = from;
      this.from = from;
      this.to = to;
      this.lerpDuration = lerpDuration;
      this.lerpProgress = 0L;
      this.resizing = true;
      this.update();
   }

   private double calculateSize() {
      double d0 = (double)(this.lerpDuration - this.lerpProgress) / (double)this.lerpDuration;
      return d0 < 1.0 ? this.to + d0 * (this.from - this.to) : this.to;
   }

   public void drawWall() {
      if (this.currentWallTick++ == 20) {
         this.currentWallTick = 0;
         Vector3f entityPosition = this.session.getPlayerEntity().position();
         float particlePosX = entityPosition.getX();
         float particlePosY = entityPosition.getY();
         float particlePosZ = entityPosition.getZ();
         if ((double)particlePosX > Math.min(this.warningMaxX, this.maxX - 5.0)) {
            this.drawWall(Vector3f.from(this.maxX + 0.5, (double)particlePosY, (double)particlePosZ), true);
         }

         if ((double)particlePosX < Math.max(this.warningMinX, this.minX + 5.0)) {
            this.drawWall(Vector3f.from(this.minX - 0.5, (double)particlePosY, (double)particlePosZ), true);
         }

         if ((double)particlePosZ > Math.min(this.warningMaxZ, this.maxZ - 5.0)) {
            this.drawWall(Vector3f.from((double)particlePosX, (double)particlePosY, this.maxZ + 0.5), false);
         }

         if ((double)particlePosZ < Math.max(this.warningMinZ, this.minZ + 5.0)) {
            this.drawWall(Vector3f.from((double)particlePosX, (double)particlePosY, this.minZ - 0.5), false);
         }
      }
   }

   private void drawWall(Vector3f position, boolean drawWallX) {
      int initialY = (int)(position.getY() - 1.0F);

      for (int y = initialY; y < initialY + 5; y++) {
         if (drawWallX) {
            float x = position.getX();

            for (int z = (int)position.getZ() - 3; z < (int)position.getZ() + 3; z++) {
               if (!((double)z < this.minZ)) {
                  if ((double)z > this.maxZ) {
                     break;
                  }

                  this.sendWorldBorderParticle(x, (float)y, (float)z);
               }
            }
         } else {
            float zx = position.getZ();

            for (int x = (int)position.getX() - 3; x < (int)position.getX() + 3; x++) {
               if (!((double)x < this.minX)) {
                  if ((double)x > this.maxX) {
                     break;
                  }

                  this.sendWorldBorderParticle((float)x, (float)y, zx);
               }
            }
         }
      }
   }

   private void sendWorldBorderParticle(float x, float y, float z) {
      LevelEventPacket effectPacket = new LevelEventPacket();
      effectPacket.setPosition(Vector3f.from(x, y, z));
      effectPacket.setType(LevelEvent.PARTICLE_DENY_BLOCK);
      this.session.getUpstream().sendPacket(effectPacket);
   }

   public void clearCollision() {
      this.xCollisionEntity = this.zCollisionEntity = null;
   }

   public void spawnOrMoveBorderCollision(Vector3f playerPosition) {
      boolean canSpawnXCollision = !((double)playerPosition.getX() > this.minX + 30.0) || !((double)playerPosition.getX() < this.maxX - 30.0);
      boolean canSpawnZCollision = !((double)playerPosition.getZ() > this.minZ + 30.0) || !((double)playerPosition.getZ() < this.maxZ - 30.0);
      if (this.xCollisionEntity == null) {
         if (canSpawnXCollision) {
            this.xCollisionEntity = this.buildCollisionEntity();
         }
      } else if (!canSpawnXCollision) {
         this.xCollisionEntity.despawnEntity();
         this.xCollisionEntity = null;
      }

      if (this.zCollisionEntity == null) {
         if (canSpawnZCollision) {
            this.zCollisionEntity = this.buildCollisionEntity();
         }
      } else if (!canSpawnZCollision) {
         this.zCollisionEntity.despawnEntity();
         this.zCollisionEntity = null;
      }

      if (this.xCollisionEntity != null || this.zCollisionEntity != null) {
         boolean insideBorderZone = this.isInsideBorderZone();
         if (insideBorderZone && !this.isResizing()) {
            if (this.xCollisionEntity != null && !this.xCollisionEntity.getFlag(EntityFlag.COLLIDABLE)) {
               this.xCollisionEntity.setFlag(EntityFlag.COLLIDABLE, true);
               this.xCollisionEntity.getMetadata().put(EntityDataTypes.HEIGHT, 25.0F);
               this.xCollisionEntity.getMetadata().put(EntityDataTypes.WIDTH, 10.0F);
               this.xCollisionEntity.updateBedrockMetadata();
            }

            if (this.zCollisionEntity != null && !this.zCollisionEntity.getFlag(EntityFlag.COLLIDABLE)) {
               this.zCollisionEntity.setFlag(EntityFlag.COLLIDABLE, true);
               this.zCollisionEntity.getMetadata().put(EntityDataTypes.HEIGHT, 25.0F);
               this.zCollisionEntity.getMetadata().put(EntityDataTypes.WIDTH, 10.0F);
               this.zCollisionEntity.updateBedrockMetadata();
            }

            this.moveBorderCollision(playerPosition);
         } else {
            if (this.xCollisionEntity != null) {
               this.removeCollisionX();
            }

            if (this.zCollisionEntity != null) {
               this.removeCollisionZ();
            }
         }
      }
   }

   private void moveBorderCollision(Vector3f playerPosition) {
      float xDistance = 5.0F - Math.ulp(Math.abs(playerPosition.getX()));
      float zDistance = 5.0F - Math.ulp(Math.abs(playerPosition.getZ()));
      if (this.xCollisionEntity != null) {
         Vector3f position = null;
         if ((double)playerPosition.getX() < Math.max(this.warningMinX, this.minX + 30.0)) {
            position = Vector3f.from(Math.floor(this.minX) - (double)xDistance, (double)(playerPosition.getY() - 10.0F), (double)playerPosition.getZ());
         }

         if ((double)playerPosition.getX() > Math.min(this.warningMaxX, this.maxX - 30.0)) {
            position = Vector3f.from(Math.floor(this.maxX) + (double)xDistance, (double)(playerPosition.getY() - 10.0F), (double)playerPosition.getZ());
         }

         if (position != null) {
            if (position.distance(this.xCollisionEntity.position()) > 500.0F) {
               this.xCollisionEntity = this.buildCollisionEntity();
            }

            this.xCollisionEntity.moveAbsolute(position, 0.0F, 0.0F, false, true);
         } else {
            this.removeCollisionX();
         }
      }

      if (this.zCollisionEntity != null) {
         Vector3f positionx = null;
         if ((double)playerPosition.getZ() > Math.min(this.warningMaxZ, this.maxZ - 30.0)) {
            positionx = Vector3f.from((double)playerPosition.getX(), (double)(playerPosition.getY() - 10.0F), Math.floor(this.maxZ) + (double)zDistance);
         }

         if ((double)playerPosition.getZ() < Math.max(this.warningMinZ, this.minZ + 30.0)) {
            positionx = Vector3f.from((double)playerPosition.getX(), (double)(playerPosition.getY() - 10.0F), Math.floor(this.minZ) - (double)zDistance);
         }

         if (positionx != null) {
            if (positionx.distance(this.zCollisionEntity.position()) > 500.0F) {
               this.zCollisionEntity = this.buildCollisionEntity();
            }

            this.zCollisionEntity.moveAbsolute(positionx, 0.0F, 0.0F, false, true);
         } else {
            this.removeCollisionZ();
         }
      }
   }

   private void removeCollisionZ() {
      if (this.zCollisionEntity != null && this.zCollisionEntity.getFlag(EntityFlag.COLLIDABLE)) {
         this.zCollisionEntity.setFlag(EntityFlag.COLLIDABLE, false);
         this.zCollisionEntity.getMetadata().put(EntityDataTypes.WIDTH, 0.0F);
         this.zCollisionEntity.getMetadata().put(EntityDataTypes.HEIGHT, 0.0F);
         this.zCollisionEntity.updateBedrockMetadata();
      }
   }

   private void removeCollisionX() {
      if (this.xCollisionEntity != null && this.xCollisionEntity.getFlag(EntityFlag.COLLIDABLE)) {
         this.xCollisionEntity.setFlag(EntityFlag.COLLIDABLE, false);
         this.xCollisionEntity.getMetadata().put(EntityDataTypes.WIDTH, 0.0F);
         this.xCollisionEntity.getMetadata().put(EntityDataTypes.HEIGHT, 0.0F);
         this.xCollisionEntity.updateBedrockMetadata();
      }
   }

   private Entity buildCollisionEntity() {
      Entity entity = new Entity(new EntitySpawnContext(this.session, VanillaEntities.ARMOR_STAND, 0, null));
      entity.setPosition(this.session.getPlayerEntity().getPosition().down(10.0F));
      entity.setFlag(EntityFlag.COLLIDABLE, true);
      entity.setFlag(EntityFlag.INVISIBLE, true);
      entity.getMetadata().put(EntityDataTypes.HEIGHT, 25.0F);
      entity.getMetadata().put(EntityDataTypes.WIDTH, 10.0F);
      entity.getMetadata().put(EntityDataTypes.HITBOX, NbtMap.EMPTY);
      entity.spawnEntity();
      return entity;
   }

   @Generated
   public void setCenter(@NonNull final Vector2d center) {
      if (center == null) {
         throw new NullPointerException("center is marked non-null but is null");
      } else {
         this.center = center;
      }
   }

   @Generated
   public void setTo(final double to) {
      this.to = to;
   }

   @Generated
   public void setFrom(final double from) {
      this.from = from;
   }

   @Generated
   public void setWarningBlocks(final int warningBlocks) {
      this.warningBlocks = warningBlocks;
   }

   @Generated
   public void setWarningDelay(final int warningDelay) {
      this.warningDelay = warningDelay;
   }

   @Generated
   public void setAbsoluteMaxSize(final int absoluteMaxSize) {
      this.absoluteMaxSize = absoluteMaxSize;
   }

   @Generated
   public void setResizing(final boolean resizing) {
      this.resizing = resizing;
   }

   @Generated
   public boolean isResizing() {
      return this.resizing;
   }
}
