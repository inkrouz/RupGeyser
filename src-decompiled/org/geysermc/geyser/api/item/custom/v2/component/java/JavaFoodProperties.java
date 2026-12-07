package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;

public interface JavaFoodProperties {
   @NonNegative
   int nutrition();

   @NonNegative
   float saturation();

   boolean canAlwaysEat();

   static JavaFoodProperties.Builder builder() {
      return GeyserApi.api().provider(JavaFoodProperties.Builder.class);
   }

   static JavaFoodProperties of(int nutrition, float saturation, boolean canAlwaysEat) {
      return builder().nutrition(nutrition).saturation(saturation).canAlwaysEat(canAlwaysEat).build();
   }

   public interface Builder extends GenericBuilder<JavaFoodProperties> {
      @This
      JavaFoodProperties.Builder nutrition(@NonNegative int nutrition);

      @This
      JavaFoodProperties.Builder saturation(@NonNegative float saturation);

      @This
      JavaFoodProperties.Builder canAlwaysEat(boolean canAlwaysEat);

      JavaFoodProperties build();
   }
}
