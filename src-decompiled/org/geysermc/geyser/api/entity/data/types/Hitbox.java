package org.geysermc.geyser.api.entity.data.types;

import org.checkerframework.common.returnsreceiver.qual.This;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.api.GeyserApi;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public interface Hitbox {
   @Experimental
   Vector3f min();

   @Experimental
   Vector3f max();

   @Experimental
   Vector3f pivot();

   @Experimental
   static Hitbox.Builder builder() {
      return GeyserApi.api().provider(Hitbox.Builder.class);
   }

   @Experimental
   public interface Builder {
      @Experimental
      @This
      Hitbox.Builder min(Vector3f min);

      @Experimental
      @This
      Hitbox.Builder max(Vector3f max);

      @Experimental
      @This
      Hitbox.Builder pivot(Vector3f pivot);

      @Experimental
      Hitbox build();
   }
}
