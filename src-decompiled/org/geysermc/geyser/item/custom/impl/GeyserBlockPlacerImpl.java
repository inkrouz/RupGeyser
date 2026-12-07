package org.geysermc.geyser.item.custom.impl;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.geyser.GeyserBlockPlacer;
import org.geysermc.geyser.api.util.Identifier;

public record GeyserBlockPlacerImpl(Identifier block, boolean useBlockIcon) implements GeyserBlockPlacer {
   public static class Builder implements GeyserBlockPlacer.Builder {
      private Identifier block;
      private boolean useBlockIcon;

      public GeyserBlockPlacerImpl.Builder block(@NonNull Identifier block) {
         Objects.requireNonNull(block, "block cannot be null");
         this.block = block;
         return this;
      }

      public GeyserBlockPlacerImpl.Builder useBlockIcon(boolean useBlockIcon) {
         this.useBlockIcon = useBlockIcon;
         return this;
      }

      @Override
      public GeyserBlockPlacer build() {
         Objects.requireNonNull(this.block, "block cannot be null");
         return new GeyserBlockPlacerImpl(this.block, this.useBlockIcon);
      }
   }
}
