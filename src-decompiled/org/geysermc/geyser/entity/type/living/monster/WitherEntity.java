package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class WitherEntity extends MonsterEntity {
   public WitherEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.metadata.put(EntityDataTypes.WITHER_AERIAL_ATTACK, (short)1);
   }

   public void setTarget1(IntEntityMetadata entityMetadata) {
      this.setTargetId(EntityDataTypes.WITHER_TARGET_A, entityMetadata);
   }

   public void setTarget2(IntEntityMetadata entityMetadata) {
      this.setTargetId(EntityDataTypes.WITHER_TARGET_B, entityMetadata);
   }

   public void setTarget3(IntEntityMetadata entityMetadata) {
      this.setTargetId(EntityDataTypes.WITHER_TARGET_C, entityMetadata);
   }

   private void setTargetId(EntityDataType<Long> entityData, IntEntityMetadata entityMetadata) {
      int entityId = entityMetadata.getPrimitiveValue();
      Entity entity = this.session.getEntityCache().getEntityByJavaId(entityId);
      if (entity != null) {
         this.metadata.put(entityData, entity.geyserId());
      } else {
         this.metadata.put(entityData, 0L);
      }
   }

   public void setInvulnerableTicks(IntEntityMetadata entityMetadata) {
      int value = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.WITHER_INVULNERABLE_TICKS, value);
      if (value >= 165) {
         this.metadata.put(EntityDataTypes.WITHER_AERIAL_ATTACK, (short)0);
      } else {
         this.metadata.put(EntityDataTypes.WITHER_AERIAL_ATTACK, (short)1);
      }
   }
}
