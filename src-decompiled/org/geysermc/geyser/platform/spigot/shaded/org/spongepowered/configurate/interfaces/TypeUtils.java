package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces;

import java.lang.reflect.Type;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.GenericTypeReflector;

final class TypeUtils {
   private TypeUtils() {
   }

   static boolean isNumeric(final Type type) {
      Type boxed = GenericTypeReflector.box(type);
      return Byte.class.equals(boxed) || Character.class.equals(boxed) || Short.class.equals(boxed) || Integer.class.equals(boxed) || Long.class.equals(boxed);
   }

   static boolean isDecimal(final Type type) {
      Type boxed = GenericTypeReflector.box(type);
      return Float.class.equals(boxed) || Double.class.equals(boxed);
   }

   static boolean isBoolean(final Type type) {
      return Boolean.class.equals(GenericTypeReflector.box(type));
   }
}
