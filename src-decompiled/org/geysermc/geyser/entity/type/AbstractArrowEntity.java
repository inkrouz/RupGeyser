package org.geysermc.geyser.entity.type;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;

public class AbstractArrowEntity extends ProjectileEntity {
   private boolean inGround;

   public AbstractArrowEntity(EntitySpawnContext context) {
      super(context);
      this.setFlag(EntityFlag.BRIBED, this.javaDefinition.type().is(EntityType.SPECTRAL_ARROW));
      this.setMotion(this.motion);
   }

   @Override
   public void tick() {
      if (!this.inGround) {
         super.tick();
      }
   }

   public void setArrowFlags(ByteEntityMetadata entityMetadata) {
      byte data = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.CRITICAL, (data & 1) == 1);
   }

   public void setInGround(BooleanEntityMetadata entityMetadata) {
      this.inGround = entityMetadata.getPrimitiveValue();
   }

   @Override
   public void setYaw(float yaw) {
   }

   @Override
   public void setPitch(float pitch) {
   }

   @Override
   public void setHeadYaw(float headYaw) {
   }

   @Override
   protected float getGravity() {
      return this.getFlag(EntityFlag.HAS_GRAVITY) ? 0.05F : 0.0F;
   }

   @Override
   protected float getDrag() {
      return this.isInWater() ? 0.6F : 0.99F;
   }

   @Override
   public void setMotion(Vector3f motion) {
      super.setMotion(motion);
      double horizontalSpeed = Math.sqrt((double)(motion.getX() * motion.getX() + motion.getZ() * motion.getZ()));
      this.setYaw((float)Math.toDegrees(Math.atan2((double)motion.getX(), (double)motion.getZ())));
      this.setPitch((float)Math.toDegrees(Math.atan2((double)motion.getY(), horizontalSpeed)));
      this.setHeadYaw(this.getYaw());
   }
}
