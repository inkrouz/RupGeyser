package org.geysermc.geyser.entity.type.living;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class AmbientEntity extends MobEntity {
   public AmbientEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }
}
