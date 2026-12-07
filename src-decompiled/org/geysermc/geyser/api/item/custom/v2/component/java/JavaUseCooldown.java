package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;
import org.geysermc.geyser.api.util.Identifier;
import org.jspecify.annotations.Nullable;

public interface JavaUseCooldown {
   @Positive
   float seconds();

   @Nullable
   Identifier cooldownGroup();

   static JavaUseCooldown.Builder builder() {
      return GeyserApi.api().provider(JavaUseCooldown.Builder.class);
   }

   public interface Builder extends GenericBuilder<JavaUseCooldown> {
      @This
      JavaUseCooldown.Builder seconds(@Positive float seconds);

      @This
      JavaUseCooldown.Builder cooldownGroup(@Nullable Identifier cooldownGroup);

      JavaUseCooldown build();
   }
}
