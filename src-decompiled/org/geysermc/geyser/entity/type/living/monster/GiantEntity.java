package org.geysermc.geyser.entity.type.living.monster;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class GiantEntity extends MonsterEntity {
   public GiantEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setScale(6.0F);
   }
}
