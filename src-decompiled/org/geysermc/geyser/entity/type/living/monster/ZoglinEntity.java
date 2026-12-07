package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;

public class ZoglinEntity extends MonsterEntity {
   public ZoglinEntity(EntitySpawnContext context) {
      super(context);
      this.metadata.put(EntityDataTypes.TARGET_EID, this.session.getPlayerEntity().geyserId());
   }

   public void setBaby(BooleanEntityMetadata entityMetadata) {
      boolean isBaby = entityMetadata.getPrimitiveValue();
      if (isBaby != this.getFlag(EntityFlag.BABY)) {
         this.setScale(isBaby ? 0.55F : 1.0F);
         this.setFlag(EntityFlag.BABY, isBaby);
         this.updatePassengerOffsets();
      }
   }

   @Override
   public float getBoundingBoxHeight() {
      float scale = this.getFlag(EntityFlag.BABY) ? 0.55F : 1.0F;
      return scale * this.javaDefinition.height();
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   @Override
   protected boolean isEnemy() {
      return true;
   }

   @Override
   public boolean useArmSwingAttack() {
      return true;
   }
}
