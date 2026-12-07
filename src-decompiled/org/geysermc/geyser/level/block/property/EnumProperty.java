package org.geysermc.geyser.level.block.property;

import java.util.Locale;
import java.util.Optional;

public final class EnumProperty<T extends Enum<T>> extends Property<T> {
   private final T[] values;

   private EnumProperty(String name, T[] values) {
      super(name);
      this.values = values;
   }

   @Override
   public int valuesCount() {
      return this.values.length;
   }

   public int indexOf(T value) {
      for (int i = 0; i < this.values.length; i++) {
         if (value == this.values[i]) {
            return i;
         }
      }

      throw new IllegalArgumentException("Property " + this + " does not have value " + value);
   }

   @Override
   public Optional<T> valueOf(String string) {
      for (T value : this.values) {
         if (value.name().toLowerCase(Locale.ROOT).equals(string)) {
            return Optional.of(value);
         }
      }

      return Optional.empty();
   }

   @SafeVarargs
   public static <T extends Enum<T>> EnumProperty<T> create(String name, T... values) {
      return new EnumProperty<>(name, values);
   }
}
