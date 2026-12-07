package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces;

import java.util.function.Consumer;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.TypeSerializerCollection;

public final class InterfaceDefaultOptions {
   private static final TypeSerializerCollection DEFAULTS = TypeSerializerCollection.builder()
      .registerAnnotated(InterfaceTypeSerializer::applicable, InterfaceTypeSerializer.INSTANCE)
      .registerAnnotatedObjects(InterfaceMiddleware.buildObjectMapperWithMiddleware().build())
      .build();

   private InterfaceDefaultOptions() {
   }

   public static ConfigurationOptions defaults() {
      return addTo(ConfigurationOptions.defaults());
   }

   public static ConfigurationOptions addTo(final ConfigurationOptions options) {
      return options.serializers(serializers -> serializers.registerAll(DEFAULTS));
   }

   public static ConfigurationOptions addTo(final ConfigurationOptions options, final Consumer<ObjectMapper.Factory.Builder> objectMapperConsumer) {
      return options.serializers(serializers -> {
         ObjectMapper.Factory.Builder builder = InterfaceMiddleware.buildObjectMapperWithMiddleware();
         objectMapperConsumer.accept(builder);
         serializers.registerAnnotated(InterfaceTypeSerializer::applicable, InterfaceTypeSerializer.INSTANCE).registerAnnotatedObjects(builder.build());
      });
   }
}
