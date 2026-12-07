package org.geysermc.geyser.util;

public enum InteractionResult {
   CONSUME(true),
   PASS(false),
   SUCCESS(true);

   private final boolean consumesAction;

   private InteractionResult(boolean consumesAction) {
      this.consumesAction = consumesAction;
   }

   public boolean consumesAction() {
      return this.consumesAction;
   }

   public boolean shouldSwing() {
      return this == SUCCESS;
   }
}
