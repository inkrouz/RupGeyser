package org.geysermc.geyser.entity.vehicle;

import org.cloudburstmc.math.GenericMath;
import org.cloudburstmc.math.TrigMath;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.erosion.util.BlockPositionIterator;
import org.geysermc.geyser.entity.type.BoatEntity;
import org.geysermc.geyser.level.block.BlockStateValues;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.Fluid;
import org.geysermc.geyser.level.block.type.BedBlock;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.level.physics.CollisionManager;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.util.BlockUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundMoveVehiclePacket;

public class BoatVehicleComponent extends VehicleComponent<BoatEntity> {
   private BoatVehicleComponent.Status status;
   private BoatVehicleComponent.Status oldStatus;
   private double waterLevel;
   private float landFriction;
   private double lastYd;
   private float deltaRotation;

   public BoatVehicleComponent(BoatEntity vehicle, float stepHeight) {
      super(vehicle, stepHeight);
      this.gravity = 0.04;
   }

   @Override
   public void tickVehicle() {
      if (this.vehicle.shouldSimulateMovement()) {
         VehicleComponent<BoatEntity>.VehicleContext context = new VehicleComponent.VehicleContext();
         context.loadSurroundingBlocks();
         this.oldStatus = this.status;
         this.status = this.getStatus(context);
         this.floatBoat(context);
         Vector3f lastRotation = this.vehicle.bedrockRotation();
         this.controlBoat();
         Vector3f motion = this.vehicle.getMotion();
         Vector3f movementMultiplier = this.getBlockMovementMultiplier(context);
         if (movementMultiplier != null) {
            motion = motion.mul(movementMultiplier);
         }

         Vector3d correctedMovement = this.vehicle.getSession().getWorldBorder().correctMovement(this.boundingBox, motion.toDouble());
         correctedMovement = this.vehicle
            .getSession()
            .getCollisionManager()
            .correctMovement(correctedMovement, this.boundingBox, this.vehicle.isOnGround(), (double)this.stepHeight, true, this.vehicle.canWalkOnLava());
         Vector3d moveDiff = motion.toDouble().sub(correctedMovement);
         this.boundingBox.translate(correctedMovement);
         context.loadSurroundingBlocks();
         boolean verticalCollision = moveDiff.getY() != 0.0;
         this.vehicle.setOnGround(verticalCollision && motion.getY() < 0.0F);
         boolean bounced = false;
         if (this.vehicle.isOnGround()) {
            Block landingBlock = this.getLandingBlock(context).block();
            if (landingBlock == Blocks.SLIME_BLOCK) {
               motion = Vector3f.from(motion.getX(), -motion.getY(), motion.getZ());
               bounced = true;
               float absY = Math.abs(motion.getY());
               if (absY < 0.1F) {
                  float mul = 0.4F + absY * 0.2F;
                  motion = motion.mul(mul, 1.0F, mul);
               }
            } else if (landingBlock instanceof BedBlock) {
               motion = Vector3f.from(motion.getX(), -motion.getY() * 0.66F, motion.getZ());
               bounced = true;
            }
         }

         if (movementMultiplier != null) {
            motion = Vector3f.ZERO;
         } else {
            motion = motion.mul(moveDiff.getX() == 0.0 ? 1.0F : 0.0F, verticalCollision && !bounced ? 0.0F : 1.0F, moveDiff.getZ() == 0.0 ? 1.0F : 0.0F);
         }

         this.moveVehicle(context.centerPos(), lastRotation);
         this.vehicle.setMotion(motion);
         this.applyBlockCollisionEffects(context);
         this.applyBlockCollisionEffects(context);
      }
   }

   @Override
   protected void sendServerboundMoveVehiclePacket(Vector3d javaPos) {
      ServerboundMoveVehiclePacket moveVehiclePacket = new ServerboundMoveVehiclePacket(
         javaPos, this.vehicle.getYaw() - 90.0F, this.vehicle.getPitch(), this.vehicle.isOnGround()
      );
      this.vehicle.getSession().sendDownstreamGamePacket(moveVehiclePacket);
   }

   private void controlBoat() {
      float acceleration = 0.0F;
      Vector2f input = this.vehicle.getSession().getPlayerEntity().getVehicleInput();
      boolean up = (double)input.getY() > 0.35;
      boolean down = (double)input.getY() < -0.35;
      boolean left = (double)input.getX() > 0.35;
      boolean right = (double)input.getX() < -0.35;
      if (left) {
         this.deltaRotation--;
      }

      if (right) {
         this.deltaRotation++;
      }

      if (right != left && !up && !down) {
         acceleration += 0.005F;
      }

      this.vehicle.setYaw(this.vehicle.getYaw() + this.deltaRotation);
      this.vehicle.setHeadYaw(this.vehicle.getYaw());
      if (up) {
         acceleration += 0.04F;
      }

      if (down) {
         acceleration -= 0.005F;
      }

      float yaw = this.vehicle.getYaw() - 90.0F;
      Vector3f motion = Vector3f.from(
         TrigMath.sin((double)(-yaw * (float) (Math.PI / 180.0))) * acceleration, 0.0F, TrigMath.cos((double)(yaw * (float) (Math.PI / 180.0))) * acceleration
      );
      this.vehicle.setMotion(this.vehicle.getMotion().add(motion));
      this.vehicle.getSession().setSteeringLeft(right && !left || up);
      this.vehicle.getSession().setSteeringRight(left && !right || up);
   }

   private void floatBoat(final VehicleComponent<BoatEntity>.VehicleContext context) {
      double gravity = -this.getGravity();
      double buoyancy = 0.0;
      float frictionMutiplier = 0.05F;
      if (this.oldStatus == BoatVehicleComponent.Status.IN_AIR
         && this.status != BoatVehicleComponent.Status.IN_AIR
         && this.status != BoatVehicleComponent.Status.ON_LAND) {
         this.waterLevel = this.getBoundingBox().getMax(Axis.Y);
         double targetY = (double)(this.getWaterLevelAbove(context) - this.vehicle.getBoundingBoxHeight()) + 0.101;
         BoundingBox box = this.boundingBox.clone();
         box.translate(0.0, targetY - this.getBoundingBox().getMin(Axis.Y), 0.0);
         boolean empty = true;
         BlockPositionIterator iter = CollisionManager.collidableBlocksIterator(this.vehicle.getSession(), box);

         while (iter.hasNext()) {
            BlockCollision collision = BlockUtils.getCollision(context.getBlockId(iter.getX(), iter.getY(), iter.getZ()));
            if (collision != null && collision.checkIntersection(Vector3i.from(iter.getX(), iter.getY(), iter.getZ()), box)) {
               empty = false;
               break;
            }

            iter.next();
         }

         if (empty) {
            this.vehicle.setMotion(this.vehicle.getMotion().mul(1.0F, 0.0F, 1.0F));
            this.boundingBox.setMiddleY(targetY + this.boundingBox.getSizeY() / 2.0);
            this.lastYd = 0.0;
         }

         this.status = BoatVehicleComponent.Status.IN_WATER;
      } else {
         if (this.status == BoatVehicleComponent.Status.IN_WATER) {
            buoyancy = (this.waterLevel - this.getBoundingBox().getMin(Axis.Y)) / (double)this.vehicle.getBoundingBoxHeight();
            frictionMutiplier = 0.9F;
         } else if (this.status == BoatVehicleComponent.Status.UNDER_FLOWING_WATER) {
            gravity = -7.0E-4;
            frictionMutiplier = 0.9F;
         } else if (this.status == BoatVehicleComponent.Status.UNDER_WATER) {
            buoyancy = 0.01F;
            frictionMutiplier = 0.45F;
         } else if (this.status == BoatVehicleComponent.Status.IN_AIR) {
            frictionMutiplier = 0.9F;
         } else if (this.status == BoatVehicleComponent.Status.ON_LAND) {
            frictionMutiplier = this.landFriction;
            this.landFriction /= 2.0F;
         }

         this.vehicle.setMotion(this.vehicle.getMotion().mul(frictionMutiplier, 1.0F, frictionMutiplier).up((float)gravity));
         this.deltaRotation *= frictionMutiplier;
         if (buoyancy > 0.0) {
            Vector3f motion = this.vehicle.getMotion();
            this.vehicle.setMotion(Vector3f.from(motion.getX(), (float)((double)motion.getY() + buoyancy * (this.gravity / 0.65)) * 0.75F, motion.getZ()));
         }
      }
   }

   private float getWaterLevelAbove(final VehicleComponent<BoatEntity>.VehicleContext context) {
      BoundingBox aabb = this.getBoundingBox();
      int minX = GenericMath.floor(aabb.getMin(Axis.X));
      int maxX = GenericMath.ceil(aabb.getMax(Axis.X));
      int minY = GenericMath.floor(aabb.getMax(Axis.Y));
      int maxY = GenericMath.ceil(aabb.getMax(Axis.Y) - this.lastYd);
      int minZ = GenericMath.floor(aabb.getMin(Axis.Z));
      int maxZ = GenericMath.ceil(aabb.getMax(Axis.Z));

      for (int y = minY; y < maxY; y++) {
         float blockHeight = 0.0F;

         for (int x = minX; x < maxX; x++) {
            for (int z = minZ; z < maxZ; z++) {
               float fluidHeight = this.getLogicalFluidHeight(Fluid.WATER, context.getBlockId(x, y, z));
               if (fluidHeight > 0.0F) {
                  blockHeight = Math.max(blockHeight, fluidHeight);
               }
            }
         }

         if (blockHeight < 1.0F) {
            return (float)y + blockHeight;
         }
      }

      return (float)(maxY + 1);
   }

   private float getGroundFriction(final VehicleComponent<BoatEntity>.VehicleContext context) {
      BoundingBox boatShape = this.getBoundingBox().clone();
      boatShape.setMiddleY(boatShape.getMin(Axis.Y) - 5.0E-4);
      boatShape.setSizeY(0.001);
      if (boatShape.isEmpty()) {
         return Float.NaN;
      } else {
         int x0 = GenericMath.floor(boatShape.getMin(Axis.X)) - 1;
         int x1 = GenericMath.ceil(boatShape.getMax(Axis.X)) + 1;
         int y0 = GenericMath.floor(boatShape.getMin(Axis.Y)) - 1;
         int y1 = GenericMath.ceil(boatShape.getMax(Axis.Y)) + 1;
         int z0 = GenericMath.floor(boatShape.getMin(Axis.Z)) - 1;
         int z1 = GenericMath.ceil(boatShape.getMax(Axis.Z)) + 1;
         float friction = 0.0F;
         int count = 0;

         for (int x = x0; x < x1; x++) {
            for (int z = z0; z < z1; z++) {
               int edges = (x != x0 && x != x1 - 1 ? 0 : 1) + (z != z0 && z != z1 - 1 ? 0 : 1);
               if (edges != 2) {
                  for (int y = y0; y < y1; y++) {
                     if (edges <= 0 || y != y0 && y != y1 - 1) {
                        BlockState state = context.getBlock(x, y, z);
                        if (!state.is(Blocks.LILY_PAD)) {
                           BlockCollision collision = BlockUtils.getCollision(state.javaId());
                           if (collision != null && collision.getBoundingBoxes().length != 0 && collision.checkIntersection(Vector3i.from(x, y, z), boatShape)) {
                              friction += BlockStateValues.getSlipperiness(state);
                              count++;
                           }
                        }
                     }
                  }
               }
            }
         }

         return friction / (float)count;
      }
   }

   private BoatVehicleComponent.Status isUnderwater(final VehicleComponent<BoatEntity>.VehicleContext context) {
      BoundingBox boatShape = this.getBoundingBox().clone();
      double maxY = boatShape.getMax(Axis.Y) + 0.001;
      int x0 = GenericMath.floor(boatShape.getMin(Axis.X));
      int x1 = GenericMath.ceil(boatShape.getMax(Axis.X));
      int y0 = GenericMath.floor(boatShape.getMax(Axis.Y));
      int y1 = GenericMath.ceil(maxY);
      int z0 = GenericMath.floor(boatShape.getMin(Axis.Z));
      int z1 = GenericMath.ceil(boatShape.getMax(Axis.Z));
      boolean underWater = false;

      for (int x = x0; x < x1; x++) {
         for (int y = y0; y < y1; y++) {
            for (int z = z0; z < z1; z++) {
               float fluidHeight = this.getLogicalFluidHeight(Fluid.WATER, context.getBlockId(x, y, z));
               if (!(fluidHeight <= 0.0F) && !(maxY > (double)((float)y + fluidHeight))) {
                  if (fluidHeight != 1.0F) {
                     return BoatVehicleComponent.Status.UNDER_FLOWING_WATER;
                  }

                  underWater = true;
               }
            }
         }
      }

      return underWater ? BoatVehicleComponent.Status.UNDER_WATER : null;
   }

   private boolean checkInWater(final VehicleComponent<BoatEntity>.VehicleContext context) {
      this.waterLevel = Double.MIN_VALUE;
      BoundingBox boatShape = this.getBoundingBox();
      int minX = GenericMath.floor(boatShape.getMin(Axis.X));
      int maxX = GenericMath.ceil(boatShape.getMax(Axis.X));
      int minY = GenericMath.floor(boatShape.getMin(Axis.Y));
      int maxY = GenericMath.ceil(boatShape.getMin(Axis.Y) + 0.001);
      int minZ = GenericMath.floor(boatShape.getMin(Axis.Z));
      int maxZ = GenericMath.ceil(boatShape.getMax(Axis.Z));

      for (int x = minX; x < maxX; x++) {
         for (int y = minY; y < maxY; y++) {
            for (int z = minZ; z < maxZ; z++) {
               float fluidHeight = this.getLogicalFluidHeight(Fluid.WATER, context.getBlockId(x, y, z));
               if (!(fluidHeight <= 0.0F)) {
                  float height = (float)y + fluidHeight;
                  this.waterLevel = Math.max((double)height, this.waterLevel);
                  if (boatShape.getMin(Axis.Y) < (double)height) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private BoatVehicleComponent.Status getStatus(final VehicleComponent<BoatEntity>.VehicleContext context) {
      BoatVehicleComponent.Status waterStatus = this.isUnderwater(context);
      if (waterStatus != null) {
         this.waterLevel = this.getBoundingBox().getMax(Axis.Y);
         return waterStatus;
      } else if (this.checkInWater(context)) {
         return BoatVehicleComponent.Status.IN_WATER;
      } else {
         float friction = this.getGroundFriction(context);
         if (friction > 0.0F) {
            this.landFriction = friction;
            return BoatVehicleComponent.Status.ON_LAND;
         } else {
            return BoatVehicleComponent.Status.IN_AIR;
         }
      }
   }

   public static enum Status {
      IN_WATER,
      UNDER_WATER,
      UNDER_FLOWING_WATER,
      ON_LAND,
      IN_AIR;
   }
}
