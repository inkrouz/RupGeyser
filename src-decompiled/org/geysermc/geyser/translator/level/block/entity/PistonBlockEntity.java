package org.geysermc.geyser.translator.level.block.entity;

import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.Map.Entry;
import lombok.Generated;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket.Flag;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.level.block.BlockStateValues;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.PistonBlock;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrays;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.PistonCache;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.util.BlockEntityUtils;
import org.geysermc.geyser.util.BlockUtils;
import org.geysermc.geyser.util.ChunkUtils;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.PistonValueType;

public class PistonBlockEntity {
   private final GeyserSession session;
   private final Vector3i position;
   private final Direction orientation;
   private final boolean sticky;
   private PistonValueType action;
   private final Object2ObjectMap<Vector3i, BlockState> attachedBlocks = new Object2ObjectOpenHashMap<>();
   private int[] flattenedAttachedBlocks = IntArrays.EMPTY_ARRAY;
   private boolean placedFinalBlocks = true;
   private float progress;
   private float lastProgress;
   private long timeSinceCompletion = 0L;
   private static final BoundingBox SOLID_BOUNDING_BOX = new BoundingBox(0.5, 0.5, 0.5, 1.0, 1.0, 1.0);
   private static final BoundingBox HONEY_BOUNDING_BOX;
   private static final int REMOVAL_DELAY = 5;

   public PistonBlockEntity(GeyserSession session, Vector3i position, Direction orientation, boolean sticky, boolean extended) {
      this.session = session;
      this.position = position;
      this.orientation = orientation;
      this.sticky = sticky;
      if (extended) {
         this.action = PistonValueType.PUSHING;
         this.progress = 1.0F;
      } else {
         this.action = PistonValueType.PULLING;
         this.progress = 0.0F;
      }

      this.lastProgress = this.progress;
   }

   public void setAction(PistonValueType action) {
      if (this.action != action) {
         this.placeFinalBlocks();
         this.removeMovingBlocks();
         this.action = action;
         if (action != PistonValueType.PUSHING && (action != PistonValueType.PULLING || !this.sticky)) {
            this.removePistonHead();
         } else {
            this.findAffectedBlocks();
            this.removeBlocks();
            this.createMovingBlocks();
         }

         this.placedFinalBlocks = false;
         switch (action) {
            case PUSHING:
               this.progress = 0.0F;
               break;
            case PULLING:
            case CANCELLED_MID_PUSH:
               this.progress = 1.0F;
         }

         this.lastProgress = this.progress;
         BlockEntityUtils.updateBlockEntity(this.session, this.buildPistonTag(), this.position);
      }
   }

   public void setAction(PistonValueType action, Map<Vector3i, BlockState> attachedBlocks) {
      this.placeFinalBlocks();
      this.removeMovingBlocks();
      this.action = action;
      if (action == PistonValueType.PUSHING || action == PistonValueType.PULLING && this.sticky) {
         if (attachedBlocks.size() <= 12) {
            this.attachedBlocks.putAll(attachedBlocks);
            this.flattenPositions();
         }

         this.removeBlocks();
         this.createMovingBlocks();
      } else {
         this.removePistonHead();
      }

      this.placedFinalBlocks = false;
      switch (action) {
         case PUSHING:
            this.progress = 0.0F;
            break;
         case PULLING:
         case CANCELLED_MID_PUSH:
            this.progress = 1.0F;
      }

      this.lastProgress = this.progress;
      BlockEntityUtils.updateBlockEntity(this.session, this.buildPistonTag(), this.position);
   }

   public void updateMovement() {
      if (this.isDone()) {
         this.timeSinceCompletion++;
      } else {
         this.timeSinceCompletion = 0L;
         this.updateProgress();
         this.pushPlayer();
         BlockEntityUtils.updateBlockEntity(this.session, this.buildPistonTag(), this.position);
      }
   }

   public void updateBlocks() {
      if (this.isDone()) {
         if (this.timeSinceCompletion == 0L) {
            this.placeFinalBlocks();
         }

         if (this.timeSinceCompletion >= 5L) {
            this.removeMovingBlocks();
         }
      }
   }

   private void removePistonHead() {
      Vector3i blockInFront = this.position.add(this.orientation.getUnitVector());
      BlockState state = this.session.getGeyser().getWorldManager().blockAt(this.session, blockInFront);
      if (state.is(Blocks.PISTON_HEAD)) {
         ChunkUtils.updateBlock(this.session, 0, blockInFront);
      } else if ((this.session.getGeyser().getWorldManager().hasOwnChunkCache() || this.session.getErosionHandler().isActive()) && state.is(Blocks.AIR)) {
         ChunkUtils.updateBlock(this.session, 0, blockInFront);
      }
   }

   private void findAffectedBlocks() {
      Set<Vector3i> blocksChecked = new ObjectOpenHashSet<>();
      Queue<Vector3i> blocksToCheck = new LinkedList<>();
      Vector3i directionOffset = this.orientation.getUnitVector();
      Vector3i movement = this.getMovement();
      blocksChecked.add(this.position);
      if (this.action == PistonValueType.PULLING) {
         blocksChecked.add(this.getPistonHeadPos());
         blocksToCheck.add(this.position.add(directionOffset.mul(2)));
      } else if (this.action == PistonValueType.PUSHING) {
         this.removePistonHead();
         blocksToCheck.add(this.position.add(directionOffset));
      }

      boolean moveBlocks = true;

      while (!blocksToCheck.isEmpty() && this.attachedBlocks.size() <= 12) {
         Vector3i blockPos = blocksToCheck.remove();
         if (blocksChecked.add(blockPos)) {
            BlockState state = this.session.getGeyser().getWorldManager().blockAt(this.session, blockPos);
            if (state.block() != Blocks.AIR) {
               if (!BlockStateValues.canPistonMoveBlock(state, this.action == PistonValueType.PUSHING)) {
                  if (!BlockStateValues.canPistonDestroyBlock(state)) {
                     moveBlocks = false;
                     break;
                  }
               } else {
                  this.attachedBlocks.put(blockPos, state);
                  if (BlockStateValues.isBlockSticky(state)) {
                     for (Direction direction : Direction.VALUES) {
                        Vector3i offset = direction.getUnitVector();
                        if (!offset.equals(movement)) {
                           Vector3i adjacentPos = blockPos.add(offset);
                           if (!adjacentPos.equals(this.position)
                              && (this.action != PistonValueType.PULLING || !this.position.add(directionOffset).equals(adjacentPos))) {
                              BlockState adjacentBlockState = this.session.getGeyser().getWorldManager().blockAt(this.session, adjacentPos);
                              if (adjacentBlockState.block() != Blocks.AIR
                                 && BlockStateValues.isBlockAttached(state, adjacentBlockState)
                                 && BlockStateValues.canPistonMoveBlock(adjacentBlockState, false)) {
                                 if (BlockStateValues.isBlockSticky(adjacentBlockState)) {
                                    blocksToCheck.add(adjacentPos);
                                 } else {
                                    this.attachedBlocks.put(adjacentPos, adjacentBlockState);
                                    blocksChecked.add(adjacentPos);
                                    blocksToCheck.add(adjacentPos.add(movement));
                                 }
                              }
                           }
                        }
                     }
                  }

                  blocksToCheck.add(blockPos.add(movement));
               }
            }
         }
      }

      if (moveBlocks && this.attachedBlocks.size() <= 12) {
         this.flattenPositions();
      } else {
         this.attachedBlocks.clear();
      }
   }

   private Vector3i getMovement() {
      return this.action == PistonValueType.PULLING ? this.orientation.reversed().getUnitVector() : this.orientation.getUnitVector();
   }

   private void removeBlocks() {
      for (Vector3i blockPos : this.attachedBlocks.keySet()) {
         ChunkUtils.updateBlock(this.session, 0, blockPos);
      }

      if (this.action != PistonValueType.PUSHING) {
         this.removePistonHead();
      }
   }

   public void pushPlayer() {
      Vector3i direction = this.orientation.getUnitVector();
      double blockMovement = (double)this.lastProgress;
      if (this.action == PistonValueType.PULLING || this.action == PistonValueType.CANCELLED_MID_PUSH) {
         blockMovement = (double)(1.0F - this.lastProgress);
      }

      boolean onGround;
      BoundingBox playerBoundingBox;
      label35: {
         if (this.session.getPlayerEntity().getVehicle() instanceof ClientVehicle clientVehicle && clientVehicle.shouldSimulateMovement()) {
            onGround = this.session.getPlayerEntity().getVehicle().isOnGround();
            playerBoundingBox = clientVehicle.getVehicleComponent().getBoundingBox();
            break label35;
         }

         onGround = this.session.getPlayerEntity().isOnGround();
         playerBoundingBox = this.session.getCollisionManager().getPlayerBoundingBox();
      }

      Vector3d shrink = Vector3i.ONE.sub(direction.abs()).toDouble().mul(2.0E-5);
      double sizeX = playerBoundingBox.getSizeX();
      double sizeY = playerBoundingBox.getSizeY();
      double sizeZ = playerBoundingBox.getSizeZ();
      playerBoundingBox.setSizeX(sizeX - shrink.getX());
      playerBoundingBox.setSizeY(sizeY - shrink.getY());
      playerBoundingBox.setSizeZ(sizeZ - shrink.getZ());
      BlockState pistonHeadId = Blocks.PISTON_HEAD.defaultBlockState().withValue(Properties.SHORT, false).withValue(Properties.FACING, this.orientation);
      this.pushPlayerBlock(pistonHeadId, this.getPistonHeadPos().toDouble(), blockMovement, playerBoundingBox, onGround);

      for (Entry<Vector3i, BlockState> entry : Object2ObjectMaps.fastIterable(this.attachedBlocks)) {
         BlockState state = entry.getValue();
         if (!state.is(Blocks.SLIME_BLOCK)) {
            Vector3d blockPos = entry.getKey().toDouble();
            this.pushPlayerBlock(state, blockPos, blockMovement, playerBoundingBox, onGround);
         }
      }

      for (Entry<Vector3i, BlockState> entryx : Object2ObjectMaps.fastIterable(this.attachedBlocks)) {
         BlockState state = entryx.getValue();
         if (state.is(Blocks.SLIME_BLOCK)) {
            Vector3d blockPos = entryx.getKey().toDouble();
            this.pushPlayerBlock(state, blockPos, blockMovement, playerBoundingBox, onGround);
         }
      }

      playerBoundingBox.setSizeX(sizeX);
      playerBoundingBox.setSizeY(sizeY);
      playerBoundingBox.setSizeZ(sizeZ);
   }

   private boolean isPlayerAttached(Vector3d blockPos, BoundingBox playerBoundingBox, boolean onGround) {
      return this.orientation.isVertical() ? false : onGround && HONEY_BOUNDING_BOX.checkIntersection(blockPos, playerBoundingBox);
   }

   private void applySlimeBlockMotion(Vector3d blockPos, BoundingBox playerBoundingBox) {
      Vector3d playerPos = Vector3d.from(playerBoundingBox.getMiddleX(), playerBoundingBox.getMiddleY(), playerBoundingBox.getMiddleZ());
      Direction movementDirection = this.orientation;
      if (this.action == PistonValueType.PULLING) {
         movementDirection = movementDirection.reversed();
      }

      Vector3f movement = this.getMovement().toFloat();
      Vector3f motion = this.session.getPistonCache().getPlayerMotion();
      double motionX = (double)motion.getX();
      double motionY = (double)motion.getY();
      double motionZ = (double)motion.getZ();
      blockPos = blockPos.add(0.5, 0.5, 0.5);
      switch (movementDirection) {
         case DOWN:
            if (playerPos.getY() < blockPos.getY()) {
               motionY = (double)movement.getY();
            }
            break;
         case UP:
            if (playerPos.getY() > blockPos.getY()) {
               motionY = (double)movement.getY();
            }
            break;
         case NORTH:
            if (playerPos.getZ() < blockPos.getZ()) {
               motionZ = (double)movement.getZ();
            }
            break;
         case SOUTH:
            if (playerPos.getZ() > blockPos.getZ()) {
               motionZ = (double)movement.getZ();
            }
            break;
         case WEST:
            if (playerPos.getX() < blockPos.getX()) {
               motionX = (double)movement.getX();
            }
            break;
         case EAST:
            if (playerPos.getX() > blockPos.getX()) {
               motionX = (double)movement.getX();
            }
      }

      this.session.getPistonCache().setPlayerMotion(Vector3f.from(motionX, motionY, motionZ));
   }

   private double getBlockIntersection(BlockCollision blockCollision, Vector3d blockPos, Vector3d extend, BoundingBox boundingBox, Direction direction) {
      Direction oppositeDirection = direction.reversed();
      double maxIntersection = 0.0;

      for (BoundingBox b : blockCollision.getBoundingBoxes()) {
         b = b.clone();
         b.extend(extend);
         b.translate(blockPos.getX(), blockPos.getY(), blockPos.getZ());
         if (b.checkIntersection(Vector3d.ZERO, boundingBox)) {
            double intersection = boundingBox.getIntersectionSize(b, direction);
            double oppositeIntersection = boundingBox.getIntersectionSize(b, oppositeDirection);
            if (intersection < oppositeIntersection) {
               maxIntersection = Math.max(intersection, maxIntersection);
            }
         }
      }

      return maxIntersection;
   }

   private void pushPlayerBlock(BlockState state, Vector3d startingPos, double blockMovement, BoundingBox playerBoundingBox, boolean onGround) {
      PistonCache pistonCache = this.session.getPistonCache();
      Vector3d movement = this.getMovement().toDouble();
      Vector3d finalBlockPos = startingPos.add(movement);
      if (SOLID_BOUNDING_BOX.checkIntersection(finalBlockPos, playerBoundingBox)) {
         pistonCache.setPlayerCollided(true);
         if (state.is(Blocks.SLIME_BLOCK)) {
            pistonCache.setPlayerSlimeCollision(true);
            this.applySlimeBlockMotion(finalBlockPos, playerBoundingBox);
         }
      }

      Vector3d blockPos = startingPos.add(movement.mul(blockMovement));
      if (state.is(Blocks.HONEY_BLOCK) && this.isPlayerAttached(blockPos, playerBoundingBox, onGround)) {
         pistonCache.setPlayerCollided(true);
         pistonCache.setPlayerAttachedToHoney(true);
         double delta = (double)Math.abs(this.progress - this.lastProgress);
         pistonCache.displacePlayer(movement.mul(delta));
      } else {
         BlockCollision blockCollision = BlockRegistries.COLLISIONS.get(state.javaId());
         if (blockCollision != null) {
            Vector3d extend = movement.mul(Math.min(1.0 - blockMovement, 0.5));
            Direction movementDirection = this.orientation;
            if (this.action == PistonValueType.PULLING) {
               movementDirection = this.orientation.reversed();
            }

            double intersection = this.getBlockIntersection(blockCollision, blockPos, extend, playerBoundingBox, movementDirection);
            if (intersection > 0.0) {
               pistonCache.setPlayerCollided(true);
               pistonCache.displacePlayer(movement.mul(intersection + 0.01));
               if (state.is(Blocks.SLIME_BLOCK)) {
                  pistonCache.setPlayerSlimeCollision(true);
                  this.applySlimeBlockMotion(blockPos, playerBoundingBox);
               }
            }
         }
      }
   }

   private BlockCollision getCollision(Vector3i blockPos) {
      return BlockUtils.getCollision(this.getAttachedBlockId(blockPos).javaId());
   }

   public double computeCollisionOffset(Vector3i blockPos, BoundingBox boundingBox, Axis axis, double movement) {
      BlockCollision blockCollision = this.getCollision(blockPos);
      if (blockCollision == null) {
         return movement;
      } else {
         double movementProgress = (double)this.progress;
         if (this.action == PistonValueType.PULLING || this.action == PistonValueType.CANCELLED_MID_PUSH) {
            movementProgress = (double)(1.0F - this.progress);
         }

         Vector3i movementVec = this.getMovement();
         double x = (double)blockPos.getX() + (double)movementVec.getX() * movementProgress;
         double y = (double)blockPos.getY() + (double)movementVec.getY() * movementProgress;
         double z = (double)blockPos.getZ() + (double)movementVec.getZ() * movementProgress;
         double adjustedMovement = blockCollision.computeCollisionOffset(x, y, z, boundingBox, axis, movement);
         if (this.getAttachedBlockId(blockPos).is(Blocks.SLIME_BLOCK) && adjustedMovement != movement) {
            this.session.getPistonCache().setPlayerSlimeCollision(true);
         }

         return adjustedMovement;
      }
   }

   public boolean checkCollision(Vector3i blockPos, BoundingBox boundingBox) {
      BlockCollision blockCollision = this.getCollision(blockPos);
      if (blockCollision == null) {
         return false;
      } else {
         double movementProgress = (double)this.progress;
         if (this.action == PistonValueType.PULLING || this.action == PistonValueType.CANCELLED_MID_PUSH) {
            movementProgress = (double)(1.0F - this.progress);
         }

         Vector3i movementVec = this.getMovement();
         double x = (double)blockPos.getX() + (double)movementVec.getX() * movementProgress;
         double y = (double)blockPos.getY() + (double)movementVec.getY() * movementProgress;
         double z = (double)blockPos.getZ() + (double)movementVec.getZ() * movementProgress;
         return blockCollision.checkIntersection(x, y, z, boundingBox);
      }
   }

   private BlockState getAttachedBlockId(Vector3i blockPos) {
      return blockPos.equals(this.getPistonHeadPos())
         ? Blocks.PISTON_HEAD.defaultBlockState().withValue(Properties.SHORT, false).withValue(Properties.FACING, this.orientation)
         : this.attachedBlocks.getOrDefault(blockPos, Blocks.AIR.defaultBlockState());
   }

   private void createMovingBlocks() {
      Map<Vector3i, PistonBlockEntity> movingBlockMap = this.session.getPistonCache().getMovingBlocksMap();
      this.attachedBlocks.forEach((blockPos, javaId) -> movingBlockMap.put(blockPos, this));
      movingBlockMap.put(this.getPistonHeadPos(), this);
      Vector3i movement = this.getMovement();
      BoundingBox playerBoundingBox = this.session.getCollisionManager().getActiveBoundingBox().clone();
      if (this.orientation == Direction.UP) {
         playerBoundingBox.extend(0.0, -256.0, 0.0);
         playerBoundingBox.setSizeX(playerBoundingBox.getSizeX() + 0.5);
         playerBoundingBox.setSizeZ(playerBoundingBox.getSizeZ() + 0.5);
      }

      this.attachedBlocks
         .forEach(
            (blockPos, state) -> {
               Vector3i newPos = blockPos.add(movement);
               if (!SOLID_BOUNDING_BOX.checkIntersection(blockPos.toDouble(), playerBoundingBox)
                  && !SOLID_BOUNDING_BOX.checkIntersection(newPos.toDouble(), playerBoundingBox)) {
                  UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
                  updateBlockPacket.getFlags().add(Flag.NEIGHBORS);
                  updateBlockPacket.getFlags().add(Flag.NETWORK);
                  updateBlockPacket.setBlockPosition(newPos);
                  updateBlockPacket.setDefinition(this.session.getBlockMappings().getBedrockMovingBlock());
                  updateBlockPacket.setDataLayer(0);
                  this.session.sendUpstreamPacket(updateBlockPacket);
                  BlockEntityUtils.updateBlockEntity(this.session, this.buildMovingBlockTag(newPos, state, this.position), newPos);
               } else {
                  this.session.getPistonCache().setPlayerCollided(true);
                  if (state.is(Blocks.SLIME_BLOCK)) {
                     this.session.getPistonCache().setPlayerSlimeCollision(true);
                  }
               }
            }
         );
   }

   private void placeFinalBlocks() {
      if (!this.placedFinalBlocks) {
         this.placedFinalBlocks = true;
         Vector3i movement = this.getMovement();
         BoundingBox playerBoundingBox = this.session.getCollisionManager().getActiveBoundingBox().clone();
         this.attachedBlocks.forEach((blockPos, unused) -> {
            blockPos = blockPos.add(movement);
            if (!SOLID_BOUNDING_BOX.checkIntersection(blockPos.toDouble(), playerBoundingBox)) {
               ChunkUtils.updateBlock(this.session, this.session.getGeyser().getWorldManager().blockAt(this.session, blockPos), blockPos);
            }
         });
         if (this.action == PistonValueType.PUSHING) {
            Vector3i pistonHeadPos = this.getPistonHeadPos().add(movement);
            if (!SOLID_BOUNDING_BOX.checkIntersection(pistonHeadPos.toDouble(), playerBoundingBox)) {
               ChunkUtils.updateBlock(
                  this.session,
                  Blocks.PISTON_HEAD.defaultBlockState().withValue(Properties.SHORT, false).withValue(Properties.FACING, this.orientation),
                  pistonHeadPos
               );
            }
         }
      }
   }

   private void removeMovingBlocks() {
      Map<Vector3i, PistonBlockEntity> movingBlockMap = this.session.getPistonCache().getMovingBlocksMap();
      this.attachedBlocks.forEach((blockPos, javaId) -> movingBlockMap.remove(blockPos));
      this.attachedBlocks.clear();
      movingBlockMap.remove(this.getPistonHeadPos());
      this.flattenedAttachedBlocks = new int[0];
   }

   private void flattenPositions() {
      this.flattenedAttachedBlocks = new int[3 * this.attachedBlocks.size()];
      int i = 0;

      for (Vector3i position : this.attachedBlocks.keySet()) {
         this.flattenedAttachedBlocks[3 * i] = position.getX();
         this.flattenedAttachedBlocks[3 * i + 1] = position.getY();
         this.flattenedAttachedBlocks[3 * i + 2] = position.getZ();
         i++;
      }
   }

   private byte getState() {
      return switch (this.action) {
         case PUSHING -> (byte)(this.isDone() ? 2 : 1);
         case PULLING -> (byte)(this.isDone() ? 0 : 3);
         default -> this.progress == 1.0F ? 2 : (byte)(this.isDone() ? 0 : 2);
      };
   }

   private Vector3i getPistonHeadPos() {
      return this.action == PistonValueType.PUSHING ? this.position : this.position.add(this.orientation.getUnitVector());
   }

   private void updateProgress() {
      switch (this.action) {
         case PUSHING:
            this.lastProgress = this.progress;
            this.progress += 0.5F;
            if (this.progress >= 1.0F) {
               this.progress = 1.0F;
            }
            break;
         case PULLING:
         case CANCELLED_MID_PUSH:
            this.lastProgress = this.progress;
            this.progress -= 0.5F;
            if (this.progress <= 0.0F) {
               this.progress = 0.0F;
            }
      }
   }

   public boolean isDone() {
      return switch (this.action) {
         case PUSHING -> this.progress == 1.0F && this.lastProgress == 1.0F;
         case PULLING, CANCELLED_MID_PUSH -> this.progress == 0.0F && this.lastProgress == 0.0F;
      };
   }

   public boolean canBeRemoved() {
      return this.isDone() && this.timeSinceCompletion > 5L;
   }

   private NbtMap buildPistonTag() {
      NbtMapBuilder builder = BlockEntityTranslator.getConstantBedrockTag("PistonArm", this.position)
         .putIntArray("AttachedBlocks", this.flattenedAttachedBlocks)
         .putFloat("Progress", this.progress)
         .putFloat("LastProgress", this.lastProgress)
         .putByte("NewState", this.getState())
         .putByte("State", this.getState())
         .putBoolean("Sticky", this.sticky)
         .putBoolean("isMovable", false);
      return builder.build();
   }

   public static NbtMap buildStaticPistonTag(Vector3i position, boolean extended, boolean sticky) {
      NbtMapBuilder builder = BlockEntityTranslator.getConstantBedrockTag("PistonArm", position)
         .putFloat("Progress", extended ? 1.0F : 0.0F)
         .putFloat("LastProgress", extended ? 1.0F : 0.0F)
         .putByte("NewState", (byte)(extended ? 2 : 0))
         .putByte("State", (byte)(extended ? 2 : 0))
         .putBoolean("Sticky", sticky)
         .putBoolean("isMovable", false);
      return builder.build();
   }

   private NbtMap buildMovingBlockTag(Vector3i position, BlockState state, Vector3i pistonPosition) {
      NbtMap movingBlock = this.session.getBlockMappings().getBedrockBlock(state).getState();
      NbtMapBuilder builder = BlockEntityTranslator.getConstantBedrockTag("MovingBlock", position)
         .putBoolean("expanding", this.action == PistonValueType.PUSHING)
         .putCompound("movingBlock", movingBlock)
         .putBoolean("isMovable", true)
         .putInt("pistonPosX", pistonPosition.getX())
         .putInt("pistonPosY", pistonPosition.getY())
         .putInt("pistonPosZ", pistonPosition.getZ());
      if (state.block() instanceof PistonBlock piston) {
         builder.putCompound("movingEntity", piston.createTag(this.session, position, state));
      }

      return builder.build();
   }

   @Generated
   public Vector3i getPosition() {
      return this.position;
   }

   @Generated
   public PistonValueType getAction() {
      return this.action;
   }

   static {
      BlockCollision blockCollision = BlockRegistries.COLLISIONS.get(Blocks.HONEY_BLOCK.defaultBlockState().javaId());
      if (blockCollision == null) {
         throw new RuntimeException("Failed to find honey block collision");
      } else {
         BoundingBox blockBoundingBox = blockCollision.getBoundingBoxes()[0];
         double honeyHeight = blockBoundingBox.getMax().getY();
         double boundingBoxHeight = 1.5 - honeyHeight;
         HONEY_BOUNDING_BOX = new BoundingBox(
            0.5, honeyHeight + boundingBoxHeight / 2.0, 0.5, blockBoundingBox.getSizeX(), boundingBoxHeight, blockBoundingBox.getSizeZ()
         );
      }
   }
}
