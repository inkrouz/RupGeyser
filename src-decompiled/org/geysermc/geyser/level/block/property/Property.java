package org.geysermc.geyser.level.block.property;

import java.util.Optional;

public abstract class Property<T extends Comparable<T>> {
   private final String name;

   protected Property(String name) {
      this.name = name;
   }

   public String name() {
      return this.name;
   }

   public abstract int valuesCount();

   public abstract int indexOf(T value);

   public abstract Optional<T> valueOf(String string);

   @Override
   public String toString() {
      return this.getClass().getSimpleName() + "[" + this.name + "]";
   }
}
