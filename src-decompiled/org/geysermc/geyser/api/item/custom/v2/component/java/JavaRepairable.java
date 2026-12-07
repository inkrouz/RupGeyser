package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;
import org.geysermc.geyser.api.util.Holders;

public interface JavaRepairable {
   Holders items();

   static JavaRepairable.Builder builder() {
      return GeyserApi.api().provider(JavaRepairable.Builder.class);
   }

   static JavaRepairable of(Holders items) {
      return builder().items(items).build();
   }

   public interface Builder extends GenericBuilder<JavaRepairable> {
      @This
      JavaRepairable.Builder items(Holders items);

      JavaRepairable build();
   }
}
