package org.geysermc.geyser.entity.type.living.monster;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.CreatureEntity;

public class MonsterEntity extends CreatureEntity {
   public MonsterEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected boolean isEnemy() {
      return true;
   }
}
