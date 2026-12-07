package org.geysermc.geyser.session.cache;

import lombok.Generated;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.session.GeyserSession;

public class TeleportCache {
   private static final float ERROR_X_AND_Z = 0.1F;
   private static final float ERROR_Y = 0.1F;
   private static final int RESEND_THRESHOLD = 20;
   private final Vector3f position;
   private final Vector3f adjustedPosition;
   private final Vector3f velocity;
   private final float pitch;
   private final float yaw;
   private final int teleportConfirmId;
   private final TeleportCache.TeleportType teleportType;
   private int unconfirmedFor = 0;

   public TeleportCache(GeyserSession session, Vector3f position, float pitch, float yaw, int teleportConfirmId) {
      this.position = position;
      this.adjustedPosition = session.getCollisionManager().adjustPositionForBedrock(position);
      this.velocity = Vector3f.ZERO;
      this.pitch = pitch;
      this.yaw = yaw;
      this.teleportConfirmId = teleportConfirmId;
      this.teleportType = TeleportCache.TeleportType.NORMAL;
   }

   public TeleportCache(
      GeyserSession session, Vector3f position, Vector3f velocity, float pitch, float yaw, int teleportConfirmId, TeleportCache.TeleportType teleportType
   ) {
      this.position = position;
      this.adjustedPosition = session.getCollisionManager().adjustPositionForBedrock(position);
      this.velocity = velocity;
      this.pitch = pitch;
      this.yaw = yaw;
      this.teleportConfirmId = teleportConfirmId;
      this.teleportType = teleportType;
   }

   public boolean canConfirm(Vector3f position) {
      float distanceX = Math.abs(this.adjustedPosition.getX() - position.getX());
      float distanceY = Math.abs(this.adjustedPosition.getY() - position.getY());
      float distanceZ = Math.abs(this.adjustedPosition.getZ() - position.getZ());
      return distanceX < 0.1F && distanceY < 0.1F && distanceZ < 0.1F;
   }

   public void incrementUnconfirmedFor() {
      this.unconfirmedFor++;
   }

   public void resetUnconfirmedFor() {
      this.unconfirmedFor = 0;
   }

   public boolean shouldResend() {
      return this.unconfirmedFor >= 20;
   }

   @Generated
   public Vector3f getPosition() {
      return this.position;
   }

   @Generated
   public Vector3f getAdjustedPosition() {
      return this.adjustedPosition;
   }

   @Generated
   public Vector3f getVelocity() {
      return this.velocity;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public int getTeleportConfirmId() {
      return this.teleportConfirmId;
   }

   @Generated
   public TeleportCache.TeleportType getTeleportType() {
      return this.teleportType;
   }

   @Generated
   public int getUnconfirmedFor() {
      return this.unconfirmedFor;
   }

   @Generated
   public void setUnconfirmedFor(final int unconfirmedFor) {
      this.unconfirmedFor = unconfirmedFor;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof TeleportCache other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (Float.compare(this.getPitch(), other.getPitch()) != 0) {
         return false;
      } else if (Float.compare(this.getYaw(), other.getYaw()) != 0) {
         return false;
      } else if (this.getTeleportConfirmId() != other.getTeleportConfirmId()) {
         return false;
      } else if (this.getUnconfirmedFor() != other.getUnconfirmedFor()) {
         return false;
      } else {
         Object this$position = this.getPosition();
         Object other$position = other.getPosition();
         if (this$position == null ? other$position == null : this$position.equals(other$position)) {
            Object this$adjustedPosition = this.getAdjustedPosition();
            Object other$adjustedPosition = other.getAdjustedPosition();
            if (this$adjustedPosition == null ? other$adjustedPosition == null : this$adjustedPosition.equals(other$adjustedPosition)) {
               Object this$velocity = this.getVelocity();
               Object other$velocity = other.getVelocity();
               if (this$velocity == null ? other$velocity == null : this$velocity.equals(other$velocity)) {
                  Object this$teleportType = this.getTeleportType();
                  Object other$teleportType = other.getTeleportType();
                  return this$teleportType == null ? other$teleportType == null : this$teleportType.equals(other$teleportType);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof TeleportCache;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + Float.floatToIntBits(this.getPitch());
      result = result * 59 + Float.floatToIntBits(this.getYaw());
      result = result * 59 + this.getTeleportConfirmId();
      result = result * 59 + this.getUnconfirmedFor();
      Object $position = this.getPosition();
      result = result * 59 + ($position == null ? 43 : $position.hashCode());
      Object $adjustedPosition = this.getAdjustedPosition();
      result = result * 59 + ($adjustedPosition == null ? 43 : $adjustedPosition.hashCode());
      Object $velocity = this.getVelocity();
      result = result * 59 + ($velocity == null ? 43 : $velocity.hashCode());
      Object $teleportType = this.getTeleportType();
      return result * 59 + ($teleportType == null ? 43 : $teleportType.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "TeleportCache(position="
         + this.getPosition()
         + ", adjustedPosition="
         + this.getAdjustedPosition()
         + ", velocity="
         + this.getVelocity()
         + ", pitch="
         + this.getPitch()
         + ", yaw="
         + this.getYaw()
         + ", teleportConfirmId="
         + this.getTeleportConfirmId()
         + ", teleportType="
         + this.getTeleportType()
         + ", unconfirmedFor="
         + this.getUnconfirmedFor()
         + ")";
   }

   public static enum TeleportType {
      NORMAL,
      KEEP_VELOCITY;
   }
}
