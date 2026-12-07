package org.geysermc.geyser.entity;

import java.util.Objects;
import java.util.concurrent.TimeUnit;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraEase;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraSetInstruction;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraSetInstruction.EaseData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.CameraInstructionPacket;
import org.cloudburstmc.protocol.common.util.OptionalBoolean;
import org.geysermc.geyser.api.bedrock.camera.CameraPerspective;
import org.geysermc.geyser.api.entity.data.GeyserEntityDataTypes;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.impl.camera.CameraDefinitions;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.MathUtils;

public final class EntitySpectateHelper {
   private static final int FIRST_PERSON_PRESET = CameraPerspective.FIRST_PERSON.ordinal();
   private static final int FREE_PRESET = CameraPerspective.FREE.ordinal();
   private static final double DISTANCE = 4.0;
   private static final float EYE_HEIGHT_RATIO = 0.85F;

   private EntitySpectateHelper() {
   }

   public static boolean isSpectating(GeyserSession session) {
      return session.getSpectatedEntity() != null;
   }

   public static void start(GeyserSession session, Entity target) {
      Entity previous = session.getSpectatedEntity();
      session.setSpectatedEntity(target);
      session.setSpectateMode(EntitySpectateHelper.SpectateMode.FIRST_PERSON);
      if (previous != null && previous != target) {
         previous.sendSpectateInvisible(false);
      }

      setSelfHidden(session, true);
      apply(session, target, EntitySpectateHelper.SpectateMode.FIRST_PERSON);
   }

   public static void stop(GeyserSession session) {
      Entity target = session.getSpectatedEntity();
      if (target != null) {
         session.setSpectatedEntity(null);
         session.setSpectateMode(EntitySpectateHelper.SpectateMode.FIRST_PERSON);
         if (target.isValid()) {
            target.sendSpectateInvisible(false);
         }

         setSelfHidden(session, false);
         CameraInstructionPacket reset = new CameraInstructionPacket();
         CameraSetInstruction defaultCamera = new CameraSetInstruction();
         defaultCamera.setPreset(CameraDefinitions.getById(FIRST_PERSON_PRESET));
         defaultCamera.setDefaultPreset(OptionalBoolean.of(true));
         reset.setSetInstruction(defaultCamera);
         session.sendUpstreamPacket(reset);
         session.scheduleInEventLoop(() -> {
            CameraInstructionPacket clear = new CameraInstructionPacket();
            clear.setClear(true);
            session.sendUpstreamPacket(clear);
         }, 150L, TimeUnit.MILLISECONDS);
      }
   }

   public static void cycleMode(GeyserSession session) {
      Entity target = session.getSpectatedEntity();
      if (target != null) {
         EntitySpectateHelper.SpectateMode mode = session.getSpectateMode().next();
         session.setSpectateMode(mode);
         apply(session, target, mode);
      }
   }

   public static void tick(GeyserSession session) {
      Entity target = session.getSpectatedEntity();
      if (target != null) {
         if (!target.isValid()) {
            stop(session);
         } else {
            sendCamera(session, target, session.getSpectateMode());
         }
      }
   }

   private static void apply(GeyserSession session, Entity target, EntitySpectateHelper.SpectateMode mode) {
      target.sendSpectateInvisible(mode == EntitySpectateHelper.SpectateMode.FIRST_PERSON);
      sendCamera(session, target, mode);
   }

   private static void setSelfHidden(GeyserSession session, boolean hidden) {
      Entity self = session.getPlayerEntity();
      self.setFlag(EntityFlag.INVISIBLE, hidden);
      self.updateBedrockMetadata();
   }

   private static void sendCamera(GeyserSession session, Entity entity, EntitySpectateHelper.SpectateMode mode) {
      float yaw = entity.getHeadYaw();
      float pitch = entity.getPitch();
      Vector3f forward = MathUtils.calculateViewVector(pitch, yaw);
      Vector3f pos = entity.position();
      double eyeY = (double)(pos.getY() + eyeHeight(entity));
      double distance;
      Vector2f rot;
      switch (mode) {
         case FIRST_PERSON:
            distance = 0.0;
            rot = Vector2f.from(pitch, yaw);
            break;
         case THIRD_PERSON_BACK:
            distance = -4.0;
            rot = Vector2f.from(pitch, yaw);
            break;
         case THIRD_PERSON_FRONT:
            distance = 4.0;
            rot = Vector2f.from(-pitch, yaw + 180.0F);
            break;
         default:
            throw new IllegalStateException("Unexpected spectate mode: " + mode);
      }

      double cx = (double)pos.getX() + (double)forward.getX() * distance;
      double cy = eyeY + (double)forward.getY() * distance;
      double cz = (double)pos.getZ() + (double)forward.getZ() * distance;
      CameraInstructionPacket packet = new CameraInstructionPacket();
      CameraSetInstruction set = new CameraSetInstruction();
      set.setPreset(CameraDefinitions.getById(FREE_PRESET));
      set.setPos(Vector3f.from(cx, cy, cz));
      set.setRot(rot);
      set.setEase(new EaseData(CameraEase.LINEAR, 0.15F));
      packet.setSetInstruction(set);
      session.sendUpstreamPacket(packet);
   }

   private static float eyeHeight(Entity entity) {
      return Objects.requireNonNullElse(entity.override(GeyserEntityDataTypes.HEIGHT), entity.getBoundingBoxHeight()) * 0.85F;
   }

   public static enum SpectateMode {
      FIRST_PERSON,
      THIRD_PERSON_BACK,
      THIRD_PERSON_FRONT;

      private static final EntitySpectateHelper.SpectateMode[] VALUES = values();

      public EntitySpectateHelper.SpectateMode next() {
         return VALUES[(this.ordinal() + 1) % VALUES.length];
      }
   }
}
