package org.geysermc.geyser.entity.type.living;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class WaterEntity extends CreatureEntity {
   public WaterEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }
}
