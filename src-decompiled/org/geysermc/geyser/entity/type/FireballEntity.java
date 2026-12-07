package org.geysermc.geyser.entity.type;

import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class FireballEntity extends ProjectileEntity {
   private final Vector3f acceleration;
   protected int futureTicks = 3;

   public FireballEntity(EntitySpawnContext context) {
      super(context.motion(Vector3f.ZERO));
      float magnitude = this.motion.length();
      if (magnitude != 0.0F) {
         this.acceleration = this.motion.div(magnitude).mul(0.1F);
      } else {
         this.acceleration = Vector3f.ZERO;
      }
   }

   private Vector3f tickMovement(Vector3f position) {
      position = position.add(this.motion);
      float drag = this.getDrag();
      this.motion = this.motion.add(this.acceleration).mul(drag);
      return position;
   }

   @Override
   protected void moveAbsoluteImmediate(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      Vector3f lastMotion = this.motion;
      Vector3f newPosition = position;

      for (int i = 0; i < this.futureTicks; i++) {
         newPosition = this.tickMovement(newPosition);
      }

      super.moveAbsoluteImmediate(newPosition, yaw, pitch, headYaw, isOnGround, teleported);
      this.position = position;
      this.motion = lastMotion;
   }

   @Override
   public void tick() {
      if (!this.removedInVoid() && this.vehicle == null) {
         this.moveAbsoluteImmediate(this.tickMovement(this.position), this.getYaw(), this.getPitch(), this.getHeadYaw(), false, false);
      }
   }
}
