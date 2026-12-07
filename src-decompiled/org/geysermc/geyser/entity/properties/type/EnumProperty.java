package org.geysermc.geyser.entity.properties.type;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.entity.property.type.GeyserEnumEntityProperty;
import org.geysermc.geyser.api.util.Identifier;

public record EnumProperty<E extends Enum<E>>(Identifier identifier, Class<E> enumClass, @NonNull E defaultValue)
   implements AbstractEnumProperty<E>,
   GeyserEnumEntityProperty<E> {
   public EnumProperty(Identifier identifier, Class<E> enumClass, @NonNull E defaultValue) {
      this.validateAllValues(identifier, Arrays.stream(enumClass.getEnumConstants()).map(value -> value.name().toLowerCase(Locale.ROOT)).toList());
      this.identifier = identifier;
      this.enumClass = enumClass;
      this.defaultValue = defaultValue;
   }

   public List<E> values() {
      return List.of(this.enumClass.getEnumConstants());
   }

   @Override
   public List<String> allBedrockValues() {
      return this.values().stream().map(value -> value.name().toLowerCase(Locale.ROOT)).toList();
   }

   public int indexOf(E value) {
      return value.ordinal();
   }

   @Override
   public int defaultIndex() {
      return this.defaultValue.ordinal();
   }
}
