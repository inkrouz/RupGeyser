package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.FlyingEntity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;

public class GhastEntity extends FlyingEntity {
   public GhastEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setGhastAttacking(BooleanEntityMetadata entityMetadata) {
      this.metadata.put(EntityDataTypes.CHARGE_AMOUNT, (byte)(entityMetadata.getPrimitiveValue() ? 1 : 0));
   }

   @Override
   protected boolean isEnemy() {
      return true;
   }
}
