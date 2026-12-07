package org.geysermc.geyser.api.item.custom.v2.component.geyser;

import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;

public interface GeyserThrowableComponent {
   boolean doSwingAnimation();

   static GeyserThrowableComponent.Builder builder() {
      return GeyserApi.api().provider(GeyserThrowableComponent.Builder.class);
   }

   static GeyserThrowableComponent of(boolean doSwingAnimation) {
      return builder().doSwingAnimation(doSwingAnimation).build();
   }

   public interface Builder extends GenericBuilder<GeyserThrowableComponent> {
      @This
      GeyserThrowableComponent.Builder doSwingAnimation(boolean doSwingAnimation);

      GeyserThrowableComponent build();
   }
}
