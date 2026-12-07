package org.geysermc.geyser.level.block.property;

import java.util.Optional;

public final class IntegerProperty extends Property<Integer> {
   private final int offset;
   private final int valuesCount;

   private IntegerProperty(String name, int low, int high) {
      super(name);
      this.offset = low;
      this.valuesCount = high - low;
   }

   @Override
   public int valuesCount() {
      return this.valuesCount;
   }

   public int indexOf(Integer value) {
      return value - this.offset;
   }

   public int low() {
      return this.offset;
   }

   public int high() {
      return this.offset + this.valuesCount;
   }

   @Override
   public Optional<Integer> valueOf(String string) {
      try {
         int value = Integer.parseInt(string);
         return value >= this.low() && value <= this.high() ? Optional.of(value) : Optional.empty();
      } catch (NumberFormatException var3) {
         return Optional.empty();
      }
   }

   public static IntegerProperty create(String name, int low, int high) {
      return new IntegerProperty(name, low, high);
   }
}
