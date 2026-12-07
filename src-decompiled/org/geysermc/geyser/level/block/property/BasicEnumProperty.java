package org.geysermc.geyser.level.block.property;

import java.util.List;
import java.util.Optional;

public final class BasicEnumProperty extends Property<String> {
   private final List<String> values;

   private BasicEnumProperty(String name, List<String> values) {
      super(name);
      this.values = values;
   }

   @Override
   public int valuesCount() {
      return this.values.size();
   }

   public int indexOf(String value) {
      int index = this.values.indexOf(value);
      if (index == -1) {
         throw new IllegalArgumentException("Property " + this + " does not have value " + value);
      } else {
         return index;
      }
   }

   public <T> T values() {
      return (T)this.values;
   }

   @Override
   public Optional<String> valueOf(String string) {
      return this.values.contains(string) ? Optional.of(string) : Optional.empty();
   }

   public static BasicEnumProperty create(String name, String... values) {
      return new BasicEnumProperty(name, List.of(values));
   }
}
