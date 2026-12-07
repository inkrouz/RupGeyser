package org.geysermc.geyser.item.custom.impl;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaRepairable;
import org.geysermc.geyser.api.util.Holders;

public record JavaRepairableImpl(@NonNull Holders items) implements JavaRepairable {
   public static class Builder implements JavaRepairable.Builder {
      private Holders items;

      public JavaRepairableImpl.Builder items(@NonNull Holders items) {
         Objects.requireNonNull(items, "items cannot be null");
         this.items = items;
         return this;
      }

      @Override
      public JavaRepairable build() {
         Objects.requireNonNull(this.items, "items cannot be null");
         return new JavaRepairableImpl(this.items);
      }
   }
}
