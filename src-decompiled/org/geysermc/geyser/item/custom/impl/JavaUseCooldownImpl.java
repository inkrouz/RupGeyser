package org.geysermc.geyser.item.custom.impl;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaUseCooldown;
import org.geysermc.geyser.api.util.Identifier;

public record JavaUseCooldownImpl(float seconds, @Nullable Identifier cooldownGroup) implements JavaUseCooldown {
   public static class Builder implements JavaUseCooldown.Builder {
      private Identifier cooldownGroup;
      private float seconds;

      public JavaUseCooldownImpl.Builder cooldownGroup(@Nullable Identifier cooldownGroup) {
         this.cooldownGroup = cooldownGroup;
         return this;
      }

      public JavaUseCooldownImpl.Builder seconds(float seconds) {
         this.seconds = seconds;
         return this;
      }

      @Override
      public JavaUseCooldown build() {
         return new JavaUseCooldownImpl(this.seconds, this.cooldownGroup);
      }
   }
}
