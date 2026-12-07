package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize;

import java.lang.reflect.Type;
import java.util.function.Predicate;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.GenericTypeReflector;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.TypeToken;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.util.EnumLookup;

final class EnumValueSerializer extends ScalarSerializer<Enum<?>> {
   EnumValueSerializer() {
      super(new TypeToken<Enum<?>>() {
      });
   }

   public Enum<?> deserialize(final Type type, final Object obj) throws SerializationException {
      String enumConstant = obj.toString();
      Enum<?> ret = EnumLookup.lookupEnum((Class<Enum<?>>)GenericTypeReflector.erase(type).asSubclass(Enum.class), enumConstant);
      if (ret == null) {
         throw new SerializationException(type, "Invalid enum constant provided, expected a value of enum, got " + enumConstant);
      } else {
         return ret;
      }
   }

   public Object serialize(final Enum<?> item, final Predicate<Class<?>> typeSupported) {
      return item.name();
   }
}
