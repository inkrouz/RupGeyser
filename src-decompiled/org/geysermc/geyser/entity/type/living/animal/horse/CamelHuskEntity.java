package org.geysermc.geyser.entity.type.living.animal.horse;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;

public class CamelHuskEntity extends CamelEntity {
   public CamelHuskEntity(EntitySpawnContext context) {
      super(context);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.CAMEL_HUSK_FOOD;
   }
}
