package org.geysermc.geyser.level.block.property;

import java.util.Optional;

public final class BooleanProperty extends Property<Boolean> {
   private BooleanProperty(String name) {
      super(name);
   }

   @Override
   public int valuesCount() {
      return 2;
   }

   public int indexOf(Boolean value) {
      return value ? 0 : 1;
   }

   @Override
   public Optional<Boolean> valueOf(String string) {
      return switch (string) {
         case "true" -> Optional.of(true);
         case "false" -> Optional.of(false);
         default -> Optional.empty();
      };
   }

   public static BooleanProperty create(String name) {
      return new BooleanProperty(name);
   }
}
