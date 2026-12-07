package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;

public class ZombieEntity extends MonsterEntity {
   private boolean convertingToDrowned = false;

   public ZombieEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setZombieBaby(BooleanEntityMetadata entityMetadata) {
      boolean isBaby = entityMetadata.getPrimitiveValue();
      this.setScale(isBaby ? 0.55F : 1.0F);
      this.setFlag(EntityFlag.BABY, isBaby);
      this.updateMountOffset();
   }

   public void setConvertingToDrowned(BooleanEntityMetadata entityMetadata) {
      this.convertingToDrowned = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.SHAKING, this.isShaking());
   }

   @Override
   protected boolean isShaking() {
      return this.convertingToDrowned || super.isShaking();
   }

   @Override
   public boolean useArmSwingAttack() {
      return true;
   }
}
