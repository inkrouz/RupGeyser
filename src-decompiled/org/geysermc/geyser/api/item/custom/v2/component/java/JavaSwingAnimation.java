package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;

public interface JavaSwingAnimation {
   @Positive
   int duration();

   static JavaSwingAnimation.Builder builder() {
      return GeyserApi.api().provider(JavaSwingAnimation.Builder.class);
   }

   static JavaSwingAnimation of(@Positive int duration) {
      return builder().duration(duration).build();
   }

   public interface Builder extends GenericBuilder<JavaSwingAnimation> {
      @This
      JavaSwingAnimation.Builder duration(@Positive int duration);

      JavaSwingAnimation build();
   }
}
