package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces;

import java.util.Locale;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.Hidden;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultBoolean;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultDecimal;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultNumeric;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultString;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.range.DecimalRange;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.range.NumericRange;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.range.StringRange;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta.Constraint;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta.Processor;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.SerializationException;

final class InterfaceMiddleware {
   private InterfaceMiddleware() {
   }

   static ObjectMapper.Factory.Builder buildObjectMapperWithMiddleware() {
      return ObjectMapper.factoryBuilder()
         .addConstraint(DecimalRange.class, Number.class, decimalRange())
         .addConstraint(NumericRange.class, Number.class, numericRange())
         .addConstraint(StringRange.class, String.class, stringRange())
         .addProcessor(Hidden.class, hiddenProcessor());
   }

   private static Constraint.Factory<DecimalRange, Number> decimalRange() {
      return (data, type) -> number -> {
            if (number != null) {
               double value = number.doubleValue();
               if (data.from() > value || data.to() < value) {
                  throw new SerializationException(
                     String.format(Locale.ROOT, "'%s' is not in the allowed range of from: %s, to: %s!", value, data.from(), data.to())
                  );
               }
            }
         };
   }

   private static Constraint.Factory<NumericRange, Number> numericRange() {
      return (data, type) -> number -> {
            if (number != null) {
               long value = number.longValue();
               if (data.from() > value || data.to() < value) {
                  throw new SerializationException(
                     String.format(Locale.ROOT, "'%s' is not in the allowed range of from: %s, to: %s!", value, data.from(), data.to())
                  );
               }
            }
         };
   }

   private static Constraint.Factory<StringRange, String> stringRange() {
      return (data, type) -> string -> {
            if (string != null) {
               int length = string.length();
               if (data.from() > length || data.to() < length) {
                  throw new SerializationException(
                     String.format(Locale.ROOT, "'%s' is not in the allowed string length range of from: %s, to: %s!", length, data.from(), data.to())
                  );
               }
            }
         };
   }

   private static Processor.AdvancedFactory<Hidden, Object> hiddenProcessor() {
      return (ignored, fieldType, element) -> {
         DefaultBoolean defaultBoolean = element.getAnnotation(DefaultBoolean.class);
         DefaultDecimal defaultDecimal = element.getAnnotation(DefaultDecimal.class);
         DefaultNumeric defaultNumeric = element.getAnnotation(DefaultNumeric.class);
         DefaultString defaultString = element.getAnnotation(DefaultString.class);
         boolean isBoolean = TypeUtils.isBoolean(fieldType);
         boolean isDecimal = TypeUtils.isDecimal(fieldType);
         boolean isNumeric = TypeUtils.isNumeric(fieldType);
         boolean isString = String.class == fieldType;
         return (value, destination) -> {
            if (isBoolean && defaultBoolean != null) {
               if (!value.equals(defaultBoolean.value())) {
                  return;
               }
            } else if (isDecimal && defaultDecimal != null) {
               if (((Number)value).doubleValue() != defaultDecimal.value()) {
                  return;
               }
            } else if (isNumeric && defaultNumeric != null) {
               if (((Number)value).longValue() != defaultNumeric.value()) {
                  return;
               }
            } else if (isString && defaultString != null && !defaultString.value().equals(value)) {
               return;
            }

            destination.parent().removeChild(destination.key());
         };
      };
   }
}
