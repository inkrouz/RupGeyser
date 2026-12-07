package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.Items;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;

public class AbstractSkeletonEntity extends MonsterEntity {
   public AbstractSkeletonEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void setMobFlags(ByteEntityMetadata entityMetadata) {
      super.setMobFlags(entityMetadata);
      byte xd = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.TARGET_EID, (xd & 4) == 4 ? this.geyserId : 0L);
      if ((xd & 4) == 4) {
         this.setFlag(EntityFlag.FACING_TARGET_TO_RANGE_ATTACK, this.isHolding(Items.BOW));
      } else {
         this.setFlag(EntityFlag.FACING_TARGET_TO_RANGE_ATTACK, false);
      }
   }

   @Override
   public boolean useArmSwingAttack() {
      return true;
   }
}
