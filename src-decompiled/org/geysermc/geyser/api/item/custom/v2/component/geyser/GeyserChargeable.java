package org.geysermc.geyser.api.item.custom.v2.component.geyser;

import java.util.List;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;
import org.geysermc.geyser.api.util.Identifier;

public interface GeyserChargeable {
   @NonNegative
   float maxDrawDuration();

   boolean chargeOnDraw();

   List<Identifier> ammunition();

   static GeyserChargeable.Builder builder() {
      return GeyserApi.api().provider(GeyserChargeable.Builder.class);
   }

   public interface Builder extends GenericBuilder<GeyserChargeable> {
      @This
      GeyserChargeable.Builder maxDrawDuration(@NonNegative float maxDrawDuration);

      @This
      GeyserChargeable.Builder chargeOnDraw(boolean chargeOnDraw);

      @This
      GeyserChargeable.Builder ammunition(Identifier ammunition);

      GeyserChargeable build();
   }
}
