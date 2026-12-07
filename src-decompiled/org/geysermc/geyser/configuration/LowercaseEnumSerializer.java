package org.geysermc.geyser.configuration;

import java.lang.reflect.Type;
import java.util.Locale;
import java.util.function.Predicate;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.TypeToken;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.ScalarSerializer;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.Scalars;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.SerializationException;

final class LowercaseEnumSerializer extends ScalarSerializer<Enum<?>> {
   LowercaseEnumSerializer() {
      super(new TypeToken<Enum<?>>() {
      });
   }

   public Enum<?> deserialize(Type type, Object obj) throws SerializationException {
      return Scalars.ENUM.deserialize(type, obj);
   }

   protected Object serialize(Enum<?> item, Predicate<Class<?>> typeSupported) {
      return item.name().toLowerCase(Locale.ROOT);
   }
}
