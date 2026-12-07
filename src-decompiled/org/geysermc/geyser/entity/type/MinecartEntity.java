package org.geysermc.geyser.entity.type;

import java.util.LinkedList;
import java.util.List;
import org.cloudburstmc.math.GenericMath;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket.Flag;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.MinecartStep;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundMoveMinecartPacket;

public class MinecartEntity extends Entity implements Tickable {
   private static final int POS_ROT_LERP_TICKS = 3;
   private final List<MinecartStep> lerpSteps = new LinkedList<>();
   private final List<MinecartStep> currentLerpSteps = new LinkedList<>();
   private MinecartStep lastCompletedStep = new MinecartStep(Vector3d.ZERO, Vector3d.ZERO, 0.0F, 0.0F, 0.0F);
   private float currentStepsTotalWeight = 0.0F;
   private int lerpDelay = 0;
   private MinecartEntity.PartialStep cachedPartialStep;
   private int cachedStepDelay;
   private float cachedDelta;
   private Vector3f lerpPosition;
   private int steps;
   protected boolean dirtyYaw;
   protected boolean dirtyHeadYaw;
   protected boolean dirtyPitch;

   public MinecartEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setCustomBlock(IntEntityMetadata entityMetadata) {
      this.metadata.put(EntityDataTypes.CUSTOM_DISPLAY, (byte)(entityMetadata.getPrimitiveValue() != 0 ? 1 : 0));
      this.metadata.put(EntityDataTypes.DISPLAY_BLOCK_STATE, this.session.getBlockMappings().getBedrockBlock(entityMetadata.getPrimitiveValue()));
   }

   public void setCustomBlockOffset(IntEntityMetadata entityMetadata) {
      this.metadata.put(EntityDataTypes.DISPLAY_OFFSET, entityMetadata.getPrimitiveValue());
   }

   @Override
   public void moveAbsolute(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      if (this.session.isUsingExperimentalMinecartLogic()) {
         super.moveAbsolute(position, yaw, pitch, headYaw, isOnGround, teleported);
      } else {
         if (position.distanceSquared(this.position) < 4096.0F && position.distanceSquared(this.session.getPlayerEntity().position()) < 4096.0F) {
            this.dirtyPitch = this.dirtyYaw = this.dirtyHeadYaw = true;
            this.setYaw(yaw);
            this.setPitch(pitch);
            this.setHeadYaw(headYaw);
            this.setOnGround(isOnGround);
            this.lerpPosition = position;
            this.steps = 3;
         } else {
            super.moveAbsolute(position, yaw, pitch, headYaw, isOnGround, teleported);
         }
      }
   }

   @Override
   public void moveRelative(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      if (this.session.isUsingExperimentalMinecartLogic()) {
         super.moveRelative(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
      } else {
         if ((relX != 0.0 || relY != 0.0 || relZ != 0.0) && this.position.distanceSquared(this.session.getPlayerEntity().position()) < 4096.0F) {
            this.dirtyPitch = pitch != this.pitch;
            this.dirtyYaw = yaw != this.yaw;
            this.dirtyHeadYaw = headYaw != this.headYaw;
            this.setYaw(yaw);
            this.setPitch(pitch);
            this.setHeadYaw(headYaw);
            this.setOnGround(isOnGround);
            this.lerpPosition = this.steps == 0 ? this.position().add(relX, relY, relZ) : this.lerpPosition.add(relX, relY, relZ);
            this.steps = 3;
         } else {
            super.moveRelative(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
         }
      }
   }

   @Override
   public void tick() {
      if (!this.session.isUsingExperimentalMinecartLogic()) {
         if (this.steps > 0) {
            float time = 1.0F / (float)this.steps;
            float lerpXTotal = GenericMath.lerp(this.position.getX(), this.lerpPosition.getX(), time);
            float lerpYTotal = GenericMath.lerp(this.position.getY(), this.lerpPosition.getY(), time);
            float lerpZTotal = GenericMath.lerp(this.position.getZ(), this.lerpPosition.getZ(), time);
            MoveEntityDeltaPacket moveEntityPacket = new MoveEntityDeltaPacket();
            moveEntityPacket.getFlags().add(Flag.TELEPORTING);
            moveEntityPacket.setRuntimeEntityId(this.geyserId);
            if (this.onGround) {
               moveEntityPacket.getFlags().add(Flag.ON_GROUND);
            }

            if (lerpXTotal != this.position.getX()) {
               moveEntityPacket.getFlags().add(Flag.HAS_X);
            }

            if (lerpYTotal != this.position.getY()) {
               moveEntityPacket.getFlags().add(Flag.HAS_Y);
            }

            if (lerpZTotal != this.position.getZ()) {
               moveEntityPacket.getFlags().add(Flag.HAS_Z);
            }

            if (this.dirtyYaw) {
               moveEntityPacket.getFlags().add(Flag.HAS_YAW);
            }

            if (this.dirtyHeadYaw) {
               moveEntityPacket.getFlags().add(Flag.HAS_HEAD_YAW);
            }

            if (this.dirtyPitch) {
               moveEntityPacket.getFlags().add(Flag.HAS_PITCH);
            }

            this.position = Vector3f.from(lerpXTotal, lerpYTotal, lerpZTotal);
            Vector3f bedrockPosition = this.bedrockPosition();
            moveEntityPacket.setX(bedrockPosition.getX());
            moveEntityPacket.setY(bedrockPosition.getY());
            moveEntityPacket.setZ(bedrockPosition.getZ());
            moveEntityPacket.setYaw(this.getYaw());
            moveEntityPacket.setPitch(this.getPitch());
            moveEntityPacket.setHeadYaw(this.getHeadYaw());
            this.dirtyPitch = this.dirtyYaw = this.dirtyHeadYaw = false;
            this.session.getQueuedImmediatelyPackets().add(moveEntityPacket);
            this.steps--;
         }
      } else {
         this.lerpDelay--;
         if (this.lerpDelay <= 0) {
            this.updateCompletedStep();
            this.currentLerpSteps.clear();
            if (!this.lerpSteps.isEmpty()) {
               this.currentLerpSteps.addAll(this.lerpSteps);
               this.lerpSteps.clear();
               this.currentStepsTotalWeight = 0.0F;

               for (MinecartStep step : this.currentLerpSteps) {
                  this.currentStepsTotalWeight = this.currentStepsTotalWeight + step.weight();
               }

               this.lerpDelay = this.currentStepsTotalWeight == 0.0F ? 0 : 3;
            }
         }

         if (this.isLerping()) {
            float delta = 1.0F;
            Vector3f position = this.getCurrentLerpPosition(delta).toFloat();
            Vector3f movement = this.getCurrentLerpMovement(delta).toFloat();
            this.setPosition(position);
            this.setMotion(movement);
            this.setYaw(180.0F - this.getCurrentLerpYaw(delta));
            this.setPitch(this.getCurrentLerpPitch(delta));
            MoveEntityDeltaPacket moveEntityPacketx = new MoveEntityDeltaPacket();
            moveEntityPacketx.setRuntimeEntityId(this.geyserId);
            Vector3f bedrockPosition = this.bedrockPosition();
            moveEntityPacketx.setX(bedrockPosition.getX());
            moveEntityPacketx.setY(bedrockPosition.getY());
            moveEntityPacketx.setZ(bedrockPosition.getZ());
            moveEntityPacketx.getFlags().add(Flag.HAS_X);
            moveEntityPacketx.getFlags().add(Flag.HAS_Y);
            moveEntityPacketx.getFlags().add(Flag.HAS_Z);
            moveEntityPacketx.setYaw(this.getYaw());
            moveEntityPacketx.setPitch(this.getPitch());
            moveEntityPacketx.getFlags().add(Flag.HAS_YAW);
            moveEntityPacketx.getFlags().add(Flag.HAS_PITCH);
            SetEntityMotionPacket entityMotionPacket = new SetEntityMotionPacket();
            entityMotionPacket.setRuntimeEntityId(this.geyserId);
            entityMotionPacket.setMotion(movement);
            this.session.getQueuedImmediatelyPackets().add(moveEntityPacketx);
            this.session.getQueuedImmediatelyPackets().add(entityMotionPacket);
         }
      }
   }

   public void handleMinecartMovePacket(ClientboundMoveMinecartPacket packet) {
      this.lerpSteps.addAll(packet.getLerpSteps());
   }

   private boolean isLerping() {
      return !this.currentLerpSteps.isEmpty();
   }

   private float getCurrentLerpPitch(float delta) {
      MinecartEntity.PartialStep partialStep = this.getCurrentLerpStep(delta);
      return lerpRotation(partialStep.delta, partialStep.previousStep.xRot(), partialStep.currentStep.xRot());
   }

   private float getCurrentLerpYaw(float delta) {
      MinecartEntity.PartialStep partialStep = this.getCurrentLerpStep(delta);
      return lerpRotation(partialStep.delta, partialStep.previousStep.yRot(), partialStep.currentStep.yRot());
   }

   private Vector3d getCurrentLerpPosition(float delta) {
      MinecartEntity.PartialStep partialStep = this.getCurrentLerpStep(delta);
      return lerp((double)partialStep.delta, partialStep.previousStep.position(), partialStep.currentStep.position());
   }

   private Vector3d getCurrentLerpMovement(float delta) {
      MinecartEntity.PartialStep partialStep = this.getCurrentLerpStep(delta);
      return lerp((double)partialStep.delta, partialStep.previousStep.movement(), partialStep.currentStep.movement());
   }

   private MinecartEntity.PartialStep getCurrentLerpStep(float delta) {
      if (this.cachedDelta != delta || this.lerpDelay != this.cachedStepDelay || this.cachedPartialStep == null) {
         float g = ((float)(3 - this.lerpDelay) + delta) / 3.0F;
         float totalWeight = 0.0F;
         float stepDelta = 1.0F;
         boolean foundStep = false;

         int step;
         for (step = 0; step < this.currentLerpSteps.size(); step++) {
            float currentWeight = this.currentLerpSteps.get(step).weight();
            if (!(currentWeight <= 0.0F)) {
               totalWeight += currentWeight;
               if ((double)totalWeight >= (double)this.currentStepsTotalWeight * (double)g) {
                  float h = totalWeight - currentWeight;
                  stepDelta = (g * this.currentStepsTotalWeight - h) / currentWeight;
                  foundStep = true;
                  break;
               }
            }
         }

         if (!foundStep) {
            step = this.currentLerpSteps.size() - 1;
         }

         MinecartStep currentStep = this.currentLerpSteps.get(step);
         MinecartStep previousStep = step > 0 ? this.currentLerpSteps.get(step - 1) : this.lastCompletedStep;
         this.cachedPartialStep = new MinecartEntity.PartialStep(stepDelta, currentStep, previousStep);
         this.cachedStepDelay = this.lerpDelay;
         this.cachedDelta = delta;
      }

      return this.cachedPartialStep;
   }

   private void updateCompletedStep() {
      this.lastCompletedStep = new MinecartStep(this.position.toDouble(), this.motion.toDouble(), this.yaw, this.pitch, 0.0F);
   }

   @Override
   public Vector3f bedrockRotation() {
      return Vector3f.from(0.0F, this.getYaw(), 0.0F);
   }

   @Override
   public boolean doesJumpDismount() {
      return false;
   }

   @Override
   protected InteractiveTag testInteraction(Hand hand) {
      if (this.javaDefinition == VanillaEntities.CHEST_MINECART || this.javaDefinition == VanillaEntities.HOPPER_MINECART) {
         return InteractiveTag.OPEN_CONTAINER;
      } else if (this.session.isSneaking() || this.javaDefinition == VanillaEntities.TNT_MINECART) {
         return InteractiveTag.NONE;
      } else {
         return !this.passengers.isEmpty() ? InteractiveTag.NONE : InteractiveTag.RIDE_MINECART;
      }
   }

   @Override
   public InteractionResult interact(Hand hand) {
      if (this.javaDefinition == VanillaEntities.CHEST_MINECART || this.javaDefinition == VanillaEntities.HOPPER_MINECART) {
         return InteractionResult.SUCCESS;
      } else if (this.session.isSneaking()) {
         return InteractionResult.PASS;
      } else {
         return !this.passengers.isEmpty() ? InteractionResult.PASS : InteractionResult.SUCCESS;
      }
   }

   private static Vector3d lerp(double delta, Vector3d start, Vector3d end) {
      return Vector3d.from(lerp(delta, start.getX(), end.getX()), lerp(delta, start.getY(), end.getY()), lerp(delta, start.getZ(), end.getZ()));
   }

   public static double lerp(double delta, double start, double end) {
      return start + delta * (end - start);
   }

   private static float lerpRotation(float delta, float start, float end) {
      return start + delta * MathUtils.wrapDegrees(end - start);
   }

   private static record PartialStep(float delta, MinecartStep currentStep, MinecartStep previousStep) {
   }
}
