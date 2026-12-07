package org.geysermc.geyser.entity.type.living.monster.cubemob;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class SlimeEntity extends AbstractCubeEntity {
   public SlimeEntity(EntitySpawnContext context) {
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
}
