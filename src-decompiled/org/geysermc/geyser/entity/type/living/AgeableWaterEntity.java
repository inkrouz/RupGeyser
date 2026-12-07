package org.geysermc.geyser.entity.type.living;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public abstract class AgeableWaterEntity extends AgeableEntity {
   public AgeableWaterEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }
}
