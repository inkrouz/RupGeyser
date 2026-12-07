package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.Tag;

public class PolarBearEntity extends AnimalEntity {
   public PolarBearEntity(EntitySpawnContext context) {
      super(context);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return null;
   }
}
