package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.common.returnsreceiver.qual.This;
import org.checkerframework.common.value.qual.IntRange;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;

public interface JavaUseEffects {
   @IntRange(
      from = 0L,
      to = 1L
   )
   float speedMultiplier();

   static JavaUseEffects.Builder builder() {
      return GeyserApi.api().provider(JavaUseEffects.Builder.class);
   }

   static JavaUseEffects of(@IntRange(from = 0L,to = 1L) float speedMultiplier) {
      return builder().speedMultiplier(speedMultiplier).build();
   }

   public interface Builder extends GenericBuilder<JavaUseEffects> {
      @This
      JavaUseEffects.Builder speedMultiplier(@IntRange(from = 0L,to = 1L) float speedMultiplier);

      JavaUseEffects build();
   }
}
