package org.geysermc.geyser.session.cache;

import java.util.Set;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.protocol.bedrock.data.InputInteractionModel;
import org.cloudburstmc.protocol.bedrock.data.InputMode;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.geysermc.geyser.entity.EntitySpectateHelper;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundPlayerInputPacket;

public final class InputCache {
   private final GeyserSession session;
   private ServerboundPlayerInputPacket inputPacket = new ServerboundPlayerInputPacket(false, false, false, false, false, false, false);
   private boolean lastHorizontalCollision;
   private int ticksSinceLastMovePacket;
   private int jumpingTicks;
   private float jumpScale;
   @MonotonicNonNull
   private InputMode inputMode;

   public InputCache(GeyserSession session) {
      this.session = session;
   }

   public void processInputs(SessionPlayerEntity entity, PlayerAuthInputPacket packet) {
      Set<PlayerAuthInputData> bedrockInput = packet.getInputData();
      if (EntitySpectateHelper.isSpectating(this.session) && bedrockInput.contains(PlayerAuthInputData.JUMP_PRESSED_RAW)) {
         EntitySpectateHelper.cycleMode(this.session);
      }

      ServerboundPlayerInputPacket oldInputPacket = this.inputPacket;
      this.inputMode = packet.getInputMode();
      boolean isMobileAndClassicMovement = this.inputMode == InputMode.TOUCH && packet.getInputInteractionModel() == InputInteractionModel.CLASSIC;
      boolean up;
      boolean down;
      boolean left;
      boolean right;
      if (this.inputMode != InputMode.MOUSE && !isMobileAndClassicMovement) {
         Vector2f analogMovement = packet.getAnalogMoveVector();
         up = analogMovement.getY() > 0.0F;
         down = analogMovement.getY() < 0.0F;
         left = analogMovement.getX() > 0.0F;
         right = analogMovement.getX() < 0.0F;
      } else {
         up = bedrockInput.contains(PlayerAuthInputData.UP);
         down = bedrockInput.contains(PlayerAuthInputData.DOWN);
         left = bedrockInput.contains(PlayerAuthInputData.LEFT);
         right = bedrockInput.contains(PlayerAuthInputData.RIGHT);
         if (isMobileAndClassicMovement) {
            if (bedrockInput.contains(PlayerAuthInputData.UP_LEFT)) {
               up = true;
               left = true;
            }

            if (bedrockInput.contains(PlayerAuthInputData.UP_RIGHT)) {
               up = true;
               right = true;
            }

            if (bedrockInput.contains(PlayerAuthInputData.DOWN_LEFT)) {
               down = true;
               left = true;
            }

            if (bedrockInput.contains(PlayerAuthInputData.DOWN_RIGHT)) {
               down = true;
               right = true;
            }
         }
      }

      boolean sneaking = this.isSneaking(bedrockInput);
      this.inputPacket = this.inputPacket
         .withForward(up)
         .withBackward(down)
         .withLeft(left)
         .withRight(right)
         .withJump(
            bedrockInput.contains(PlayerAuthInputData.JUMP_CURRENT_RAW)
               || bedrockInput.contains(PlayerAuthInputData.JUMP_DOWN)
               || bedrockInput.contains(PlayerAuthInputData.AUTO_JUMPING_IN_WATER)
         )
         .withShift(this.session.isShouldSendSneak() || sneaking)
         .withSprint(bedrockInput.contains(PlayerAuthInputData.SPRINT_DOWN));
      if (this.session.isSneaking() != sneaking) {
         if (sneaking) {
            this.session.startSneaking(true);
         } else {
            this.session.stopSneaking(true);
         }
      } else if (sneaking && !entity.getFlag(EntityFlag.BLOCKING) && !entity.getFlag(EntityFlag.USING_ITEM) && this.session.attemptToBlock()) {
         entity.updateBedrockMetadata();
      }

      if (oldInputPacket != this.inputPacket) {
         this.session.sendDownstreamGamePacket(this.inputPacket);
      }

      this.session.setShouldSendSneak(false);
   }

   public boolean wasJumping() {
      return this.inputPacket.isJump();
   }

   public void markPositionPacketSent() {
      this.ticksSinceLastMovePacket = 0;
   }

   public boolean shouldSendPositionReminder() {
      return ++this.ticksSinceLastMovePacket >= 20;
   }

   public boolean lastHorizontalCollision() {
      return this.lastHorizontalCollision;
   }

   public boolean isSneaking(Set<PlayerAuthInputData> authInputData) {
      if (this.session.isFlying()) {
         return authInputData.contains(PlayerAuthInputData.DESCEND) || authInputData.contains(PlayerAuthInputData.SNEAK_DOWN);
      } else {
         boolean sneaking = this.session.isSneaking();

         for (PlayerAuthInputData authInput : authInputData) {
            switch (authInput) {
               case STOP_SNEAKING:
                  sneaking = false;
                  break;
               case START_SNEAKING:
                  sneaking = true;
                  break;
               case PERSIST_SNEAK:
                  if (this.inputMode == InputMode.TOUCH && this.session.getPlayerEntity().isInsideScaffolding()) {
                     return authInputData.contains(PlayerAuthInputData.DESCEND_BLOCK) && authInputData.contains(PlayerAuthInputData.SNEAK_CURRENT_RAW);
                  }
            }
         }

         return sneaking;
      }
   }

   @Generated
   public void setLastHorizontalCollision(final boolean lastHorizontalCollision) {
      this.lastHorizontalCollision = lastHorizontalCollision;
   }

   @Generated
   public int getJumpingTicks() {
      return this.jumpingTicks;
   }

   @Generated
   public void setJumpingTicks(final int jumpingTicks) {
      this.jumpingTicks = jumpingTicks;
   }

   @Generated
   public float getJumpScale() {
      return this.jumpScale;
   }

   @Generated
   public void setJumpScale(final float jumpScale) {
      this.jumpScale = jumpScale;
   }

   @Generated
   @MonotonicNonNull
   public InputMode getInputMode() {
      return this.inputMode;
   }

   @Generated
   public void setInputMode(@MonotonicNonNull final InputMode inputMode) {
      this.inputMode = inputMode;
   }
}
