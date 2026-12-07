package org.geysermc.geyser.item.custom.impl;

import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.item.custom.v2.component.geyser.GeyserThrowableComponent;

public record GeyserThrowableComponentImpl(boolean doSwingAnimation) implements GeyserThrowableComponent {
   public static class Builder implements GeyserThrowableComponent.Builder {
      private boolean doSwingAnimation = true;

      @This
      @Override
      public GeyserThrowableComponent.Builder doSwingAnimation(boolean doSwingAnimation) {
         this.doSwingAnimation = doSwingAnimation;
         return this;
      }

      @Override
      public GeyserThrowableComponent build() {
         return new GeyserThrowableComponentImpl(this.doSwingAnimation);
      }
   }
}
