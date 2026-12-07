package org.geysermc.geyser.entity.type.living.animal;

import java.util.Locale;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.RegistryCache;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public interface VariantHolder<BedrockVariant extends VariantHolder.BuiltIn> {
   default void setVariant(IntEntityMetadata variant) {
      this.setVariantFromJavaId(variant.getPrimitiveValue());
   }

   default void setVariantFromJavaId(int variant) {
      this.setBedrockVariant((BedrockVariant)this.variantRegistry().value(this.getSession(), variant));
   }

   GeyserSession getSession();

   JavaRegistryKey<? extends BedrockVariant> variantRegistry();

   void setBedrockVariant(BedrockVariant bedrockVariant);

   static <BuiltInVariant extends Enum<? extends VariantHolder.BuiltIn>> RegistryCache.RegistryReader<BuiltInVariant> reader(
      Class<BuiltInVariant> clazz, BuiltInVariant fallback
   ) {
      BuiltInVariant[] variants = (BuiltInVariant[])clazz.getEnumConstants();
      if (variants == null) {
         throw new IllegalArgumentException("Class is not an enum");
      } else {
         return context -> {
            for (BuiltInVariant variant : variants) {
               if (((VariantHolder.BuiltIn)variant).javaIdentifier().equals(context.id())) {
                  return variant;
               }
            }

            return fallback;
         };
      }
   }

   public interface BuiltIn {
      String name();

      default Key javaIdentifier() {
         return MinecraftKey.key(this.name().toLowerCase(Locale.ROOT));
      }
   }
}
