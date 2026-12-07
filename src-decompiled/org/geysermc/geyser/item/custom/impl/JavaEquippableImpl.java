package org.geysermc.geyser.item.custom.impl;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaEquippable;

public record JavaEquippableImpl(JavaEquippable.EquipmentSlot slot) implements JavaEquippable {
   public static class Builder implements JavaEquippable.Builder {
      private JavaEquippable.EquipmentSlot slot;

      @Override
      public JavaEquippable.Builder slot(@NonNull JavaEquippable.EquipmentSlot slot) {
         Objects.requireNonNull(slot, "slot cannot be null");
         this.slot = slot;
         return this;
      }

      @Override
      public JavaEquippable build() {
         Objects.requireNonNull(this.slot, "slot cannot be null");
         return new JavaEquippableImpl(this.slot);
      }
   }
}
