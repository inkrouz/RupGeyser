package org.geysermc.geyser.entity.type.living.animal.farm;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.animal.TemperatureVariantAnimal;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;

public class ChickenEntity extends TemperatureVariantAnimal {
   public ChickenEntity(EntitySpawnContext context) {
      super(context);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.CHICKEN_FOOD;
   }

   @Override
   public JavaRegistryKey<TemperatureVariantAnimal.BuiltInVariant> variantRegistry() {
      return JavaRegistries.CHICKEN_VARIANT;
   }
}
