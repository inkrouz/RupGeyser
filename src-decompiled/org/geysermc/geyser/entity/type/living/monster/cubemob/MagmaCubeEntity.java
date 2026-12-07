package org.geysermc.geyser.entity.type.living.monster.cubemob;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class MagmaCubeEntity extends AbstractCubeEntity {
   public MagmaCubeEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected boolean isEnemy() {
      return true;
   }

   @Override
   public boolean isBaby() {
      return false;
   }

   @Override
   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      this.updateJump(isOnGround);
      super.moveRelativeRaw(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
   }

   @Override
   public void moveAbsoluteRaw(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      this.updateJump(isOnGround);
      super.moveAbsoluteRaw(position, yaw, pitch, headYaw, isOnGround, teleported);
   }

   public void updateJump(boolean newOnGround) {
      if (newOnGround != this.onGround) {
         this.metadata.put(EntityDataTypes.CLIENT_EVENT, (byte)(newOnGround ? 1 : 2));
         this.updateBedrockMetadata();
      }
   }
}
