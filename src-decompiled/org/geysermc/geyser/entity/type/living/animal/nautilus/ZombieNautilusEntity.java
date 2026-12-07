package org.geysermc.geyser.entity.type.living.animal.nautilus;

import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.type.EnumProperty;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.animal.VariantHolder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.RegistryCache;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.util.MinecraftKey;

public class ZombieNautilusEntity extends AbstractNautilusEntity implements VariantHolder<ZombieNautilusEntity.BuiltInVariant> {
   public static final EnumProperty<ZombieNautilusEntity.BuiltInVariant> VARIANT_ENUM_PROPERTY = new EnumProperty<>(
      Identifier.of("variant"), ZombieNautilusEntity.BuiltInVariant.class, ZombieNautilusEntity.BuiltInVariant.DEFAULT
   );
   public static final RegistryCache.RegistryReader<ZombieNautilusEntity.BuiltInVariant> VARIANT_READER = VariantHolder.reader(
      ZombieNautilusEntity.BuiltInVariant.class, ZombieNautilusEntity.BuiltInVariant.DEFAULT
   );

   public ZombieNautilusEntity(EntitySpawnContext context) {
      super(context, 1.1F);
   }

   public void setBedrockVariant(ZombieNautilusEntity.BuiltInVariant variant) {
      VARIANT_ENUM_PROPERTY.apply(this.propertyManager, variant);
      this.updateBedrockEntityProperties();
   }

   @Override
   public JavaRegistryKey<ZombieNautilusEntity.BuiltInVariant> variantRegistry() {
      return JavaRegistries.ZOMBIE_NAUTILUS_VARIANT;
   }

   public static enum BuiltInVariant implements VariantHolder.BuiltIn {
      DEFAULT("temperate"),
      CORAL("warm");

      private final String javaId;

      private BuiltInVariant(String javaId) {
         this.javaId = javaId;
      }

      @Override
      public Key javaIdentifier() {
         return MinecraftKey.key(this.javaId);
      }
   }
}
