package org.geysermc.geyser.api.item.custom.v2.component.geyser;

import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;
import org.geysermc.geyser.api.util.Identifier;

public interface GeyserBlockPlacer {
   Identifier block();

   boolean useBlockIcon();

   static GeyserBlockPlacer.Builder builder() {
      return GeyserApi.api().provider(GeyserBlockPlacer.Builder.class);
   }

   static GeyserBlockPlacer of(Identifier block, boolean useBlockIcon) {
      return builder().block(block).useBlockIcon(useBlockIcon).build();
   }

   public interface Builder extends GenericBuilder<GeyserBlockPlacer> {
      @This
      GeyserBlockPlacer.Builder block(Identifier block);

      @This
      GeyserBlockPlacer.Builder useBlockIcon(boolean useBlockIcon);

      GeyserBlockPlacer build();
   }
}
