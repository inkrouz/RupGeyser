package org.geysermc.geyser.entity.vehicle;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.TrigMath;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket.Flag;
import org.geysermc.erosion.util.BlockPositionIterator;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.LivingEntity;
import org.geysermc.geyser.level.block.BlockStateValues;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.Fluid;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BedBlock;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.TrapDoorBlock;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.level.physics.CollisionManager;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectDoublePair;
import org.geysermc.geyser.session.cache.tags.BlockTag;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.translator.collision.SolidCollision;
import org.geysermc.geyser.util.BlockUtils;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundMoveVehiclePacket;

public class VehicleComponent<T extends Entity & ClientVehicle> {
   private static final ObjectDoublePair<Fluid> EMPTY_FLUID_PAIR = ObjectDoublePair.of(Fluid.EMPTY, 0.0);
   private static final float MAX_LOGICAL_FLUID_HEIGHT = 0.8888889F;
   private static final float BASE_SLIPPERINESS_CUBED = 0.21600002F;
   private static final float MIN_VELOCITY = 0.003F;
   protected final T vehicle;
   protected final BoundingBox boundingBox;
   private boolean inWater;
   protected float stepHeight;
   protected float moveSpeed;
   protected double gravity;
   protected double waterMovementEfficiency;
   protected double movementEfficiency;
   protected double scale;
   protected int effectLevitation;
   protected boolean effectSlowFalling;
   protected boolean effectWeaving;

   public VehicleComponent(T vehicle, float stepHeight) {
      this.vehicle = vehicle;
      this.stepHeight = stepHeight;
      this.moveSpeed = (float)Builtin.MOVEMENT_SPEED.getDef();
      this.gravity = Builtin.GRAVITY.getDef();
      this.waterMovementEfficiency = Builtin.WATER_MOVEMENT_EFFICIENCY.getDef();
      this.movementEfficiency = Builtin.WATER_MOVEMENT_EFFICIENCY.getDef();
      this.scale = Builtin.SCALE.getDef();
      double width = (double)vehicle.getBoundingBoxWidth();
      double height = (double)vehicle.getBoundingBoxHeight();
      this.boundingBox = new BoundingBox(
         (double)vehicle.position().getX(), (double)vehicle.position().getY() + height / 2.0, (double)vehicle.position().getZ(), width, height, width
      );
   }

   public void setWidth(float width) {
      this.boundingBox.setSizeX((double)width);
      this.boundingBox.setSizeZ((double)width);
   }

   public void setHeight(float height) {
      this.boundingBox.translate(0.0, ((double)height - this.boundingBox.getSizeY()) / 2.0, 0.0);
      this.boundingBox.setSizeY((double)height);
   }

   public void moveAbsolute(double x, double y, double z) {
      this.boundingBox.setMiddleX(x);
      this.boundingBox.setMiddleY(y + this.boundingBox.getSizeY() / 2.0);
      this.boundingBox.setMiddleZ(z);
   }

   public void moveAbsolute(Vector3d vec) {
      this.moveAbsolute(vec.getX(), vec.getY(), vec.getZ());
   }

   public void moveRelative(double x, double y, double z) {
      this.boundingBox.translate(x, y, z);
   }

   public void moveRelative(Vector3d vec) {
      this.boundingBox.translate(vec);
   }

   public void setEffect(Effect effect, int effectAmplifier) {
      switch (effect) {
         case LEVITATION:
            this.effectLevitation = effectAmplifier + 1;
            break;
         case SLOW_FALLING:
            this.effectSlowFalling = true;
            break;
         case WEAVING:
            this.effectWeaving = true;
      }
   }

   public void removeEffect(Effect effect) {
      switch (effect) {
         case LEVITATION:
            this.effectLevitation = 0;
            break;
         case SLOW_FALLING:
            this.effectSlowFalling = false;
            break;
         case WEAVING:
            this.effectWeaving = false;
      }
   }

   public void setStepHeight(float stepHeight) {
      this.stepHeight = MathUtils.clamp(stepHeight, 1.0F, 10.0F);
   }

   public void setGravity(double gravity) {
      this.gravity = MathUtils.constrain(gravity, -1.0, 1.0);
   }

   public Vector3d correctMovement(Vector3d movement) {
      return this.vehicle
         .getSession()
         .getCollisionManager()
         .correctMovement(movement, this.boundingBox, this.vehicle.isOnGround(), (double)this.stepHeight, true, this.vehicle.canWalkOnLava());
   }

   public void onMount() {
      this.vehicle.getSession().getPlayerEntity().setVehicleInput(Vector2f.ZERO);
      this.vehicle.getSession().getPlayerEntity().setVehicleJumpStrength(0);
   }

   public void onDismount() {
   }

   public void tickVehicle() {
      if (this.vehicle.shouldSimulateMovement()) {
         VehicleComponent<T>.VehicleContext ctx = new VehicleComponent.VehicleContext();
         ctx.loadSurroundingBlocks();
         ObjectDoublePair<Fluid> fluidHeight = this.updateFluidMovement(ctx);
         this.inWater = fluidHeight.left() == Fluid.WATER;
         switch ((Fluid)fluidHeight.left()) {
            case WATER:
               this.waterMovement(ctx, fluidHeight.rightDouble());
               break;
            case LAVA:
               if (this.vehicle.canWalkOnLava() && ctx.centerBlock().is(Blocks.LAVA)) {
                  this.landMovement(ctx);
               } else {
                  this.lavaMovement(ctx, fluidHeight.rightDouble());
               }
               break;
            case EMPTY:
               this.landMovement(ctx);
         }
      }
   }

   public boolean isPushedByFluid() {
      return true;
   }

   public boolean canFloatWhileRidden() {
      return false;
   }

   public float getEyeHeight() {
      return 0.0F;
   }

   protected void updateRotation() {
      Vector2f rot = this.getRiddenRotation();
      this.vehicle.setYaw(rot.getX());
      this.vehicle.setHeadYaw(rot.getX());
      this.vehicle.setPitch(rot.getY());
   }

   protected ObjectDoublePair<Fluid> updateFluidMovement(VehicleComponent<T>.VehicleContext ctx) {
      BoundingBox box = this.boundingBox.clone();
      box.expand(-0.001);
      Vector3d min = box.getMin();
      Vector3d max = box.getMax();
      BlockPositionIterator iter = BlockPositionIterator.fromMinMax(
         min.getFloorX(), min.getFloorY(), min.getFloorZ(), max.getFloorX(), max.getFloorY(), max.getFloorZ()
      );
      double waterHeight = this.getFluidHeightAndApplyMovement(ctx, iter, Fluid.WATER, 0.014, min.getY());
      double lavaHeight = this.getFluidHeightAndApplyMovement(
         ctx, iter, Fluid.LAVA, this.vehicle.getSession().getDimensionType().ultrawarm() ? 0.007 : 0.0023333333333333335, min.getY()
      );
      if (lavaHeight > 0.0 && this.vehicle.getJavaDefinition().is(EntityType.STRIDER)) {
         Vector3i blockPos = ctx.centerPos().toInt();
         if (CollisionManager.FLUID_COLLISION.isBelow(blockPos.getY(), this.boundingBox) && !ctx.getBlock(blockPos.up()).is(Blocks.LAVA)) {
            this.vehicle.setOnGround(true);
         } else {
            this.vehicle.setMotion(this.vehicle.getMotion().mul(0.5F).add(0.0F, 0.05F, 0.0F));
         }
      }

      if (waterHeight > 0.0) {
         return ObjectDoublePair.of(Fluid.WATER, waterHeight);
      } else {
         return lavaHeight > 0.0 ? ObjectDoublePair.of(Fluid.LAVA, lavaHeight) : EMPTY_FLUID_PAIR;
      }
   }

   protected double getFluidHeightAndApplyMovement(VehicleComponent<T>.VehicleContext ctx, BlockPositionIterator iter, Fluid fluid, double speed, double minY) {
      Vector3d totalVelocity = Vector3d.ZERO;
      double maxFluidHeight = 0.0;
      int fluidBlocks = 0;
      iter.reset();

      for (; iter.hasNext(); iter.next()) {
         int blockId = ctx.getBlockId(iter);
         if (BlockStateValues.getFluid(blockId) == fluid) {
            Vector3i blockPos = Vector3i.from(iter.getX(), iter.getY(), iter.getZ());
            float worldFluidHeight = this.getWorldFluidHeight(fluid, blockId);
            double vehicleFluidHeight = (double)((float)blockPos.getY() + worldFluidHeight) - minY;
            if (!(vehicleFluidHeight < 0.0)) {
               boolean flowBlocked = worldFluidHeight != 1.0F;
               Vector3d velocity = Vector3d.ZERO;

               for (Direction direction : Direction.HORIZONTAL) {
                  Vector3i adjacentBlockPos = blockPos.add(direction.getUnitVector());
                  int adjacentBlockId = ctx.getBlockId(adjacentBlockPos);
                  Fluid adjacentFluid = BlockStateValues.getFluid(adjacentBlockId);
                  float fluidHeightDiff = 0.0F;
                  if (adjacentFluid == fluid) {
                     fluidHeightDiff = this.getLogicalFluidHeight(fluid, blockId) - this.getLogicalFluidHeight(fluid, adjacentBlockId);
                  } else if (adjacentFluid == Fluid.EMPTY) {
                     BlockCollision adjacentBlockCollision = BlockUtils.getCollision(adjacentBlockId);
                     if (adjacentBlockCollision == null) {
                        float adjacentFluidHeight = this.getLogicalFluidHeight(fluid, ctx.getBlockId(adjacentBlockPos.add(Direction.DOWN.getUnitVector())));
                        if (adjacentFluidHeight != -1.0F) {
                           fluidHeightDiff = this.getLogicalFluidHeight(fluid, blockId) - (adjacentFluidHeight - 0.8888889F);
                        }
                     } else if (!flowBlocked) {
                        flowBlocked = this.isFlowBlocked(fluid, adjacentBlockId);
                     }
                  }

                  if (fluidHeightDiff != 0.0F) {
                     velocity = velocity.add(direction.getUnitVector().toDouble().mul(fluidHeightDiff));
                  }
               }

               if (worldFluidHeight == 1.0F) {
                  if (!flowBlocked) {
                     Vector3i blockPosUp = blockPos.up();

                     for (Direction direction : Direction.HORIZONTAL) {
                        flowBlocked = this.isFlowBlocked(fluid, ctx.getBlockId(blockPosUp.add(direction.getUnitVector())));
                        if (flowBlocked) {
                           break;
                        }
                     }
                  }

                  if (flowBlocked) {
                     velocity = this.javaNormalize(velocity).add(0.0, -6.0, 0.0);
                  }
               }

               velocity = this.javaNormalize(velocity);
               maxFluidHeight = Math.max(vehicleFluidHeight, maxFluidHeight);
               if (maxFluidHeight < 0.4) {
                  velocity = velocity.mul(maxFluidHeight);
               }

               totalVelocity = totalVelocity.add(velocity);
               fluidBlocks++;
            }
         }
      }

      if (!totalVelocity.equals(Vector3d.ZERO) && this.isPushedByFluid()) {
         Vector3f motion = this.vehicle.getMotion();
         totalVelocity = this.javaNormalize(totalVelocity.mul(1.0 / (double)fluidBlocks));
         totalVelocity = totalVelocity.mul(speed);
         if (totalVelocity.length() < 0.0045 && Math.abs(motion.getX()) < 0.003F && Math.abs(motion.getZ()) < 0.003F) {
            totalVelocity = this.javaNormalize(totalVelocity).mul(0.0045);
         }

         this.vehicle.setMotion(motion.add(totalVelocity.toFloat()));
      }

      return maxFluidHeight;
   }

   protected Vector3d javaNormalize(Vector3d vec) {
      double len = vec.length();
      return len < 1.0E-5F ? Vector3d.ZERO : Vector3d.from(vec.getX() / len, vec.getY() / len, vec.getZ() / len);
   }

   protected float getWorldFluidHeight(Fluid fluidType, int blockId) {
      return switch (fluidType) {
         case WATER -> (float)BlockStateValues.getWaterHeight(blockId);
         case LAVA -> (float)BlockStateValues.getLavaHeight(blockId);
         case EMPTY -> -1.0F;
      };
   }

   protected float getLogicalFluidHeight(Fluid fluidType, int blockId) {
      return Math.min(this.getWorldFluidHeight(fluidType, blockId), 0.8888889F);
   }

   protected boolean isFlowBlocked(Fluid fluid, int adjacentBlockId) {
      if (BlockState.of(adjacentBlockId).is(Blocks.ICE)) {
         return false;
      } else {
         return BlockStateValues.getFluid(adjacentBlockId) == fluid ? false : BlockUtils.getCollision(adjacentBlockId) instanceof SolidCollision;
      }
   }

   protected void waterMovement(VehicleComponent<T>.VehicleContext ctx, double height) {
      double gravity = this.getGravity();
      float drag = this.vehicle.getFlag(EntityFlag.SPRINTING) ? 0.9F : this.getWaterSlowDown();
      double originalY = ctx.centerPos().getY();
      boolean falling = this.vehicle.getMotion().getY() <= 0.0F;
      boolean horizontalCollision = this.travel(ctx, 0.02F);
      if (horizontalCollision && this.isClimbing(ctx)) {
         this.vehicle.setMotion(Vector3f.from(this.vehicle.getMotion().getX(), 0.2F, this.vehicle.getMotion().getZ()));
      }

      this.vehicle.setMotion(this.vehicle.getMotion().mul(drag, 0.8F, drag));
      this.vehicle.setMotion(this.getFluidGravity(gravity, falling));
      if (horizontalCollision && this.shouldApplyFluidJumpBoost(ctx, originalY)) {
         this.vehicle.setMotion(Vector3f.from(this.vehicle.getMotion().getX(), 0.3F, this.vehicle.getMotion().getZ()));
      }

      if (this.canFloatWhileRidden() && height > ((double)this.getEyeHeight() * this.scale < 0.4 ? 0.0 : 0.4)) {
         this.vehicle.setMotion(this.vehicle.getMotion().add(0.0F, 0.04F, 0.0F));
      }
   }

   protected float getWaterSlowDown() {
      return 0.8F;
   }

   protected void lavaMovement(VehicleComponent<T>.VehicleContext ctx, double lavaHeight) {
      double gravity = this.getGravity();
      double originalY = ctx.centerPos().getY();
      boolean falling = this.vehicle.getMotion().getY() <= 0.0F;
      boolean horizontalCollision = this.travel(ctx, 0.02F);
      if (lavaHeight <= (this.boundingBox.getSizeY() * 0.85 < 0.4 ? 0.0 : 0.4)) {
         this.vehicle.setMotion(this.vehicle.getMotion().mul(0.5F, 0.8F, 0.5F));
         this.vehicle.setMotion(this.getFluidGravity(gravity, falling));
      } else {
         this.vehicle.setMotion(this.vehicle.getMotion().mul(0.5F));
      }

      this.vehicle.setMotion(this.vehicle.getMotion().down((float)(gravity / 4.0)));
      if (horizontalCollision && this.shouldApplyFluidJumpBoost(ctx, originalY)) {
         this.vehicle.setMotion(Vector3f.from(this.vehicle.getMotion().getX(), 0.3F, this.vehicle.getMotion().getZ()));
      }
   }

   protected void landMovement(VehicleComponent<T>.VehicleContext ctx) {
      double gravity = this.getGravity();
      float slipperiness = BlockStateValues.getSlipperiness(this.getVelocityBlock(ctx));
      float drag = this.vehicle.isOnGround() ? 0.91F * slipperiness : 0.91F;
      float speed = this.vehicle.getVehicleSpeed() * (this.vehicle.isOnGround() ? 0.21600002F / (slipperiness * slipperiness * slipperiness) : 0.1F);
      boolean horizontalCollision = this.travel(ctx, speed);
      if (this.isClimbing(ctx)) {
         Vector3f motion = this.vehicle.getMotion();
         this.vehicle
            .setMotion(
               Vector3f.from(
                  MathUtils.clamp(motion.getX(), -0.15F, 0.15F),
                  horizontalCollision ? 0.2F : Math.max(motion.getY(), -0.15F),
                  MathUtils.clamp(motion.getZ(), -0.15F, 0.15F)
               )
            );
      }

      if (this.effectLevitation > 0) {
         this.vehicle.setMotion(this.vehicle.getMotion().up((0.05F * (float)this.effectLevitation - this.vehicle.getMotion().getY()) * 0.2F));
      } else {
         this.vehicle.setMotion(this.vehicle.getMotion().down((float)gravity));
      }

      this.vehicle.setMotion(this.vehicle.getMotion().mul(drag, 0.98F, drag));
   }

   protected boolean shouldApplyFluidJumpBoost(VehicleComponent<T>.VehicleContext ctx, double originalY) {
      BoundingBox box = this.boundingBox.clone();
      box.translate(this.vehicle.getMotion().toDouble().up(0.6F - ctx.centerPos().getY() + originalY));
      box.expand(-1.0E-7);
      BlockPositionIterator iter = CollisionManager.collidableBlocksIterator(this.vehicle.getSession(), box);
      iter.reset();

      while (iter.hasNext()) {
         int blockId = ctx.getBlockId(iter);
         BlockCollision blockCollision = BlockUtils.getCollision(blockId);
         if (blockCollision == null && BlockStateValues.getFluid(blockId) != Fluid.EMPTY) {
            blockCollision = CollisionManager.SOLID_COLLISION;
         }

         if (blockCollision != null && blockCollision.checkIntersection((double)iter.getX(), (double)iter.getY(), (double)iter.getZ(), box)) {
            return false;
         }

         iter.next();
      }

      return true;
   }

   protected Vector3f getFluidGravity(double gravity, boolean falling) {
      Vector3f motion = this.vehicle.getMotion();
      if (gravity != 0.0 && !this.vehicle.getFlag(EntityFlag.SPRINTING)) {
         float newY = (float)((double)motion.getY() - gravity / 16.0);
         if (falling && Math.abs(motion.getY() - 0.005F) >= 0.003F && Math.abs(newY) < 0.003F) {
            newY = -0.003F;
         }

         return Vector3f.from(motion.getX(), newY, motion.getZ());
      } else {
         return motion;
      }
   }

   @Nullable
   protected Vector3f getBlockMovementMultiplier(VehicleComponent<T>.VehicleContext ctx) {
      BoundingBox box = this.boundingBox.clone();
      box.expand(-1.0E-7);
      Vector3i min = box.getMin().toInt();
      Vector3i max = box.getMax().toInt();

      for (int x = max.getX(); x >= min.getX(); x--) {
         for (int y = max.getY(); y >= min.getY(); y--) {
            for (int z = max.getZ(); z >= min.getZ(); z--) {
               Block block = ctx.getBlock(x, y, z).block();
               Vector3f multiplier = null;
               if (block == Blocks.COBWEB) {
                  if (this.effectWeaving) {
                     multiplier = Vector3f.from(0.5, 0.25, 0.5);
                  } else {
                     multiplier = Vector3f.from(0.25, 0.05F, 0.25);
                  }
               } else if (block == Blocks.POWDER_SNOW) {
                  multiplier = Vector3f.from(0.9F, 1.5, 0.9F);
               } else if (block == Blocks.SWEET_BERRY_BUSH) {
                  multiplier = Vector3f.from(0.8F, 0.75, 0.8F);
               }

               if (multiplier != null) {
                  return multiplier;
               }
            }
         }
      }

      return null;
   }

   protected void applyBlockCollisionEffects(VehicleComponent<T>.VehicleContext ctx) {
      BoundingBox box = this.boundingBox.clone();
      box.expand(-1.0E-7);
      Vector3i min = box.getMin().toInt();
      Vector3i max = box.getMax().toInt();
      BlockPositionIterator iter = BlockPositionIterator.fromMinMax(min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
      iter.reset();

      for (; iter.hasNext(); iter.next()) {
         BlockState blockState = ctx.getBlock(iter);
         if (blockState.is(Blocks.HONEY_BLOCK)) {
            this.onHoneyBlockCollision();
         } else if (blockState.is(Blocks.BUBBLE_COLUMN)) {
            this.onBubbleColumnCollision(blockState.getValue(Properties.DRAG));
         }
      }
   }

   protected void onHoneyBlockCollision() {
      if (!this.vehicle.isOnGround() && !(this.vehicle.getMotion().getY() >= -0.08F)) {
         Vector3f motion = this.vehicle.getMotion();
         float mul = motion.getY() < -0.13F ? -0.05F / motion.getY() : 1.0F;
         this.vehicle.setMotion(Vector3f.from(motion.getX() * mul, -0.05F, motion.getZ() * mul));
      }
   }

   protected void onBubbleColumnCollision(boolean drag) {
      Vector3f motion = this.vehicle.getMotion();
      this.vehicle
         .setMotion(Vector3f.from(motion.getX(), drag ? Math.max(-0.3F, motion.getY() - 0.03F) : Math.min(0.7F, motion.getY() + 0.06F), motion.getZ()));
   }

   protected boolean travel(VehicleComponent<T>.VehicleContext ctx, float speed) {
      Vector3f motion = this.vehicle.getMotion();
      motion = Vector3f.from(
         Math.abs(motion.getX()) < 0.003F ? 0.0F : motion.getX(),
         Math.abs(motion.getY()) < 0.003F ? 0.0F : motion.getY(),
         Math.abs(motion.getZ()) < 0.003F ? 0.0F : motion.getZ()
      );
      Vector3f lastRotation = this.vehicle.bedrockRotation();
      this.updateRotation();
      Vector2f playerInput = this.vehicle.getSession().getPlayerEntity().getVehicleInput();
      Vector3f riddenInput = this.vehicle.getRiddenInput(playerInput.mul(0.98F));
      if (this.vehicle.isAlive()) {
         motion = motion.add(this.getInputVector(ctx, speed, riddenInput));
      }

      Vector3f movementMultiplier = this.getBlockMovementMultiplier(ctx);
      if (movementMultiplier != null) {
         motion = motion.mul(movementMultiplier);
      }

      Vector3d correctedMovement = this.vehicle.getSession().getWorldBorder().correctMovement(this.boundingBox, motion.toDouble());
      correctedMovement = this.vehicle
         .getSession()
         .getCollisionManager()
         .correctMovement(correctedMovement, this.boundingBox, this.vehicle.isOnGround(), (double)this.stepHeight, true, this.vehicle.canWalkOnLava());
      this.boundingBox.translate(correctedMovement);
      ctx.loadSurroundingBlocks();
      Vector3d moveDiff = motion.toDouble().sub(correctedMovement);
      this.vehicle.setOnGround(moveDiff.getY() != 0.0 && motion.getY() < 0.0F);
      boolean horizontalCollision = moveDiff.getX() != 0.0 || moveDiff.getZ() != 0.0;
      boolean bounced = false;
      if (this.vehicle.isOnGround()) {
         Block landingBlock = this.getLandingBlock(ctx).block();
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
         motion = motion.mul(moveDiff.getX() == 0.0 ? 1.0F : 0.0F, moveDiff.getY() != 0.0 && !bounced ? 0.0F : 1.0F, moveDiff.getZ() == 0.0 ? 1.0F : 0.0F);
      }

      this.moveVehicle(ctx.centerPos(), lastRotation);
      this.vehicle.setMotion(motion);
      this.applyBlockCollisionEffects(ctx);
      float velocityMultiplier = this.getVelocityMultiplier(ctx);
      this.vehicle.setMotion(this.vehicle.getMotion().mul(velocityMultiplier, 1.0F, velocityMultiplier));
      return horizontalCollision;
   }

   protected boolean isClimbing(VehicleComponent<T>.VehicleContext ctx) {
      if (!this.vehicle.canClimb()) {
         return false;
      } else {
         BlockState blockState = ctx.centerBlock();
         if (blockState.block().is(this.vehicle.getSession(), BlockTag.CLIMBABLE)) {
            return true;
         } else if (blockState.block() instanceof TrapDoorBlock && blockState.getValue(Properties.OPEN)) {
            BlockState ladderState = ctx.getBlock(ctx.centerPos().toInt().down());
            return ladderState.is(Blocks.LADDER) && ladderState.getValue(Properties.HORIZONTAL_FACING) == blockState.getValue(Properties.HORIZONTAL_FACING);
         } else {
            return false;
         }
      }
   }

   protected Vector3f getInputVector(VehicleComponent<T>.VehicleContext ctx, float speed, Vector3f input) {
      double lenSquared = (double)input.lengthSquared();
      if (lenSquared < 1.0E-7) {
         return Vector3f.ZERO;
      } else {
         if (lenSquared > 1.0) {
            input = input.normalize();
         }

         input = input.mul(speed);
         float yaw = this.vehicle.getYaw();
         float sin = TrigMath.sin((double)yaw * (Math.PI / 180.0));
         float cos = TrigMath.cos((double)yaw * (Math.PI / 180.0));
         return Vector3f.from(input.getX() * cos - input.getZ() * sin, input.getY(), input.getZ() * cos + input.getX() * sin);
      }
   }

   protected Vector2f getRiddenRotation() {
      LivingEntity player = this.vehicle.getSession().getPlayerEntity();
      return Vector2f.from(player.getYaw(), player.getPitch() * 0.5F);
   }

   protected void moveVehicle(Vector3d javaPos, Vector3f lastRotation) {
      MoveEntityDeltaPacket moveEntityDeltaPacket = new MoveEntityDeltaPacket();
      moveEntityDeltaPacket.setRuntimeEntityId(this.vehicle.geyserId());
      if (this.vehicle.isOnGround()) {
         moveEntityDeltaPacket.getFlags().add(Flag.ON_GROUND);
      }

      Vector3f oldBedrockPos = this.vehicle.bedrockPosition();
      this.vehicle.setPosition(javaPos.toFloat());
      Vector3f newBedrockPos = this.vehicle.bedrockPosition();
      if (oldBedrockPos.getX() != newBedrockPos.getX()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_X);
         moveEntityDeltaPacket.setX(newBedrockPos.getX());
      }

      if (oldBedrockPos.getY() != newBedrockPos.getY()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_Y);
         moveEntityDeltaPacket.setY(newBedrockPos.getY());
      }

      if (oldBedrockPos.getZ() != newBedrockPos.getZ()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_Z);
         moveEntityDeltaPacket.setZ(newBedrockPos.getZ());
      }

      if (this.vehicle.getPitch() != lastRotation.getX()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_PITCH);
         moveEntityDeltaPacket.setPitch(this.vehicle.getPitch());
      }

      if (this.vehicle.getYaw() != lastRotation.getY()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_YAW);
         moveEntityDeltaPacket.setYaw(this.vehicle.getYaw());
      }

      if (this.vehicle.getHeadYaw() != lastRotation.getZ()) {
         moveEntityDeltaPacket.getFlags().add(Flag.HAS_HEAD_YAW);
         moveEntityDeltaPacket.setHeadYaw(this.vehicle.getHeadYaw());
      }

      if (!moveEntityDeltaPacket.getFlags().isEmpty()) {
         this.vehicle.getSession().sendUpstreamPacket(moveEntityDeltaPacket);
      }

      this.sendServerboundMoveVehiclePacket(javaPos);
   }

   protected void sendServerboundMoveVehiclePacket(Vector3d javaPos) {
      ServerboundMoveVehiclePacket moveVehiclePacket = new ServerboundMoveVehiclePacket(
         javaPos, this.vehicle.getYaw(), this.vehicle.getPitch(), this.vehicle.isOnGround()
      );
      this.vehicle.getSession().sendDownstreamGamePacket(moveVehiclePacket);
   }

   protected double getGravity() {
      if (!this.vehicle.getFlag(EntityFlag.HAS_GRAVITY)) {
         return 0.0;
      } else {
         return this.vehicle.getMotion().getY() <= 0.0F && this.effectSlowFalling ? Math.min(0.01, this.gravity) : this.gravity;
      }
   }

   @Nullable
   private Vector3i getSupportingBlockPos(VehicleComponent<T>.VehicleContext ctx) {
      Vector3i result = null;
      if (this.vehicle.isOnGround()) {
         BoundingBox box = this.boundingBox.clone();
         box.extend(0.0, -1.0E-6, 0.0);
         Vector3i min = box.getMin().toInt();
         Vector3i max = box.getMax().toInt();
         BlockPositionIterator iter = BlockPositionIterator.fromMinMax(min.getX(), min.getY(), min.getZ(), max.getX(), min.getY(), max.getZ());
         double minDistance = Double.MAX_VALUE;
         iter.reset();

         for (; iter.hasNext(); iter.next()) {
            Vector3i blockPos = Vector3i.from(iter.getX(), iter.getY(), iter.getZ());
            int blockId = ctx.getBlockId(iter);
            BlockCollision blockCollision;
            if (this.vehicle.canWalkOnLava()) {
               blockCollision = this.vehicle.getSession().getCollisionManager().getCollisionLavaWalking(blockId, blockPos.getY(), this.boundingBox);
            } else {
               blockCollision = BlockUtils.getCollision(blockId);
            }

            if (blockCollision != null && blockCollision.checkIntersection(blockPos, box)) {
               double distance = ctx.centerPos().distanceSquared(blockPos.toDouble().add(0.5F, 0.5F, 0.5F));
               if (distance <= minDistance) {
                  minDistance = distance;
                  result = blockPos;
               }
            }
         }
      }

      return result;
   }

   protected BlockState getBlockUnderSupport(VehicleComponent<T>.VehicleContext ctx, float dist) {
      Vector3i supportingBlockPos = ctx.supportingBlockPos();
      Vector3i blockPos;
      if (supportingBlockPos != null) {
         blockPos = Vector3i.from((double)supportingBlockPos.getX(), Math.floor(ctx.centerPos().getY() - (double)dist), (double)supportingBlockPos.getZ());
      } else {
         blockPos = ctx.centerPos().sub(0.0F, dist, 0.0F).toInt();
      }

      return ctx.getBlock(blockPos);
   }

   protected BlockState getLandingBlock(VehicleComponent<T>.VehicleContext ctx) {
      return this.getBlockUnderSupport(ctx, 0.2F);
   }

   protected BlockState getVelocityBlock(VehicleComponent<T>.VehicleContext ctx) {
      return this.getBlockUnderSupport(ctx, 0.500001F);
   }

   protected float getVelocityMultiplier(VehicleComponent<T>.VehicleContext ctx) {
      Block block = ctx.centerBlock().block();
      if (block == Blocks.WATER || block == Blocks.BUBBLE_COLUMN) {
         return 1.0F;
      } else if (block != Blocks.SOUL_SAND && block != Blocks.HONEY_BLOCK) {
         block = this.getVelocityBlock(ctx).block();
         return block != Blocks.SOUL_SAND && block != Blocks.HONEY_BLOCK ? 1.0F : 0.4F;
      } else {
         return 0.4F;
      }
   }

   protected float getJumpVelocityMultiplier(VehicleComponent<T>.VehicleContext ctx) {
      Block block = ctx.centerBlock().block();
      if (block == Blocks.HONEY_BLOCK) {
         return 0.5F;
      } else {
         block = this.getVelocityBlock(ctx).block();
         return block == Blocks.HONEY_BLOCK ? 0.5F : 1.0F;
      }
   }

   protected Fluid checkForFluid(VehicleComponent<T>.VehicleContext ctx) {
      Fluid result = Fluid.EMPTY;
      BoundingBox box = this.boundingBox.clone();
      box.expand(-0.001);
      Vector3d min = box.getMin();
      Vector3d max = box.getMax();
      BlockPositionIterator iter = BlockPositionIterator.fromMinMax(
         min.getFloorX(), min.getFloorY(), min.getFloorZ(), max.getFloorX(), max.getFloorY(), max.getFloorZ()
      );
      iter.reset();

      for (; iter.hasNext(); iter.next()) {
         BlockState blockState = ctx.getBlock(iter);
         if (blockState.is(Blocks.WATER)) {
            return Fluid.WATER;
         }

         if (blockState.is(Blocks.LAVA)) {
            result = Fluid.LAVA;
         }
      }

      return result;
   }

   @Generated
   public BoundingBox getBoundingBox() {
      return this.boundingBox;
   }

   @Generated
   public boolean isInWater() {
      return this.inWater;
   }

   @Generated
   public float getMoveSpeed() {
      return this.moveSpeed;
   }

   @Generated
   public void setMoveSpeed(final float moveSpeed) {
      this.moveSpeed = moveSpeed;
   }

   @Generated
   public double getWaterMovementEfficiency() {
      return this.waterMovementEfficiency;
   }

   @Generated
   public double getMovementEfficiency() {
      return this.movementEfficiency;
   }

   @Generated
   public double getScale() {
      return this.scale;
   }

   @Generated
   public void setWaterMovementEfficiency(final double waterMovementEfficiency) {
      this.waterMovementEfficiency = waterMovementEfficiency;
   }

   @Generated
   public void setMovementEfficiency(final double movementEfficiency) {
      this.movementEfficiency = movementEfficiency;
   }

   @Generated
   public void setScale(final double scale) {
      this.scale = scale;
   }

   protected class VehicleContext {
      private Vector3d centerPos;
      private Vector3d cachePos;
      private BlockState centerBlock;
      private Vector3i supportingBlockPos;
      private BlockPositionIterator blockIter;
      private int[] blocks;

      protected void loadSurroundingBlocks() {
         this.centerPos = VehicleComponent.this.boundingBox.getBottomCenter();
         if (this.cachePos == null || this.cachePos.distanceSquared(this.centerPos) > 1.0) {
            BoundingBox box = VehicleComponent.this.boundingBox.clone();
            box.expand(2.0001);
            Vector3i min = box.getMin().toInt();
            Vector3i max = box.getMax().toInt();
            this.blockIter = BlockPositionIterator.fromMinMax(min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
            this.blocks = VehicleComponent.this.vehicle
               .getSession()
               .getGeyser()
               .getWorldManager()
               .getBlocksAt(VehicleComponent.this.vehicle.getSession(), this.blockIter);
            this.cachePos = this.centerPos;
         }

         this.centerBlock = this.getBlock(this.centerPos.toInt());
         this.supportingBlockPos = null;
      }

      protected Vector3d centerPos() {
         return this.centerPos;
      }

      protected BlockState centerBlock() {
         return this.centerBlock;
      }

      protected Vector3i supportingBlockPos() {
         if (this.supportingBlockPos == null) {
            this.supportingBlockPos = VehicleComponent.this.getSupportingBlockPos(this);
         }

         return this.supportingBlockPos;
      }

      protected int getBlockId(int x, int y, int z) {
         int index = this.blockIter.getIndex(x, y, z);
         if (index == -1) {
            VehicleComponent.this.vehicle.getSession().getGeyser().getLogger().debug("[client-vehicle] Block cache miss");
            return VehicleComponent.this.vehicle.getSession().getGeyser().getWorldManager().getBlockAt(VehicleComponent.this.vehicle.getSession(), x, y, z);
         } else {
            return this.blocks[index];
         }
      }

      protected int getBlockId(Vector3i pos) {
         return this.getBlockId(pos.getX(), pos.getY(), pos.getZ());
      }

      protected int getBlockId(BlockPositionIterator iter) {
         return this.getBlockId(iter.getX(), iter.getY(), iter.getZ());
      }

      protected BlockState getBlock(int x, int y, int z) {
         return BlockState.of(this.getBlockId(x, y, z));
      }

      protected BlockState getBlock(Vector3i pos) {
         return BlockState.of(this.getBlockId(pos.getX(), pos.getY(), pos.getZ()));
      }

      protected BlockState getBlock(BlockPositionIterator iter) {
         return BlockState.of(this.getBlockId(iter.getX(), iter.getY(), iter.getZ()));
      }
   }
}
