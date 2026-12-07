package org.geysermc.geyser.api.predicate.context.item;

import org.checkerframework.checker.index.qual.Positive;
import org.geysermc.geyser.api.GeyserApi;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ChargedProjectile {
   ChargedProjectile.ChargeType type();

   @Positive
   int count();

   static ChargedProjectile of(ChargedProjectile.ChargeType type, @Positive int count) {
      return GeyserApi.api().provider(ChargedProjectile.class, type, count);
   }

   public static enum ChargeType {
      ARROW,
      ROCKET;
   }
}
