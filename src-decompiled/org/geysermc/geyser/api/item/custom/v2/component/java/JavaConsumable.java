package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;

public interface JavaConsumable {
   @Positive
   float consumeSeconds();

   JavaConsumable.Animation animation();

   static JavaConsumable.Builder builder() {
      return GeyserApi.api().provider(JavaConsumable.Builder.class);
   }

   static JavaConsumable of(float consumeSeconds, JavaConsumable.Animation animation) {
      return builder().consumeSeconds(consumeSeconds).animation(animation).build();
   }

   public static enum Animation {
      NONE,
      EAT,
      DRINK,
      BLOCK,
      BOW,
      SPEAR,
      CROSSBOW,
      SPYGLASS,
      BRUSH;
   }

   public interface Builder extends GenericBuilder<JavaConsumable> {
      @This
      JavaConsumable.Builder consumeSeconds(@Positive float consumeSeconds);

      @This
      JavaConsumable.Builder animation(JavaConsumable.Animation animation);

      JavaConsumable build();
   }
}
