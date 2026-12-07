package org.geysermc.geyser.entity.type.living.animal;

import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.type.EnumProperty;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.session.cache.RegistryCache;

public abstract class TemperatureVariantAnimal extends AnimalEntity implements VariantHolder<TemperatureVariantAnimal.BuiltInVariant> {
   public static final EnumProperty<TemperatureVariantAnimal.BuiltInVariant> TEMPERATE_VARIANT_PROPERTY = new EnumProperty<>(
      Identifier.of("climate_variant"), TemperatureVariantAnimal.BuiltInVariant.class, TemperatureVariantAnimal.BuiltInVariant.TEMPERATE
   );
   public static final RegistryCache.RegistryReader<TemperatureVariantAnimal.BuiltInVariant> VARIANT_READER = VariantHolder.reader(
      TemperatureVariantAnimal.BuiltInVariant.class, TemperatureVariantAnimal.BuiltInVariant.TEMPERATE
   );

   public TemperatureVariantAnimal(EntitySpawnContext context) {
      super(context);
   }

   public void setBedrockVariant(TemperatureVariantAnimal.BuiltInVariant variant) {
      TEMPERATE_VARIANT_PROPERTY.apply(this.propertyManager, variant);
      this.updateBedrockEntityProperties();
   }

   public static enum BuiltInVariant implements VariantHolder.BuiltIn {
      TEMPERATE,
      WARM,
      COLD;
   }
}
