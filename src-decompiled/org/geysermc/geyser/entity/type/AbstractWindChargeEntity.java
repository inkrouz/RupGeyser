package org.geysermc.geyser.entity.type;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class AbstractWindChargeEntity extends ThrowableItemEntity {
   public AbstractWindChargeEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void tick() {
      super.tick();
   }

   @Override
   protected float getDrag() {
      return 1.0F;
   }
}
