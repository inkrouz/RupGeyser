package org.geysermc.geyser.api.util;

import java.util.List;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface Holders {
   static Holders of(Identifier identifier) {
      return builder().with(identifier).build();
   }

   static Holders of(List<Identifier> identifiers) {
      Holders.Builder builder = builder();
      identifiers.forEach(builder::with);
      return builder.build();
   }

   static Holders ofTag(Identifier tag) {
      return builder().tag(tag).build();
   }

   static Holders.Builder builder() {
      return GeyserApi.api().provider(Holders.Builder.class);
   }

   public interface Builder extends GenericBuilder<Holders> {
      @This
      Holders.Builder with(Identifier identifier);

      @This
      Holders.Builder tag(Identifier tag);

      Holders build();
   }
}
