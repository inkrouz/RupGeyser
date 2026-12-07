package org.geysermc.geyser.item.custom.impl.predicates;

import java.util.Objects;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.predicate.context.item.ChargedProjectile;

public record GeyserChargedProjectile(@NonNull ChargedProjectile.ChargeType type, @Positive int count) implements ChargedProjectile {
   public GeyserChargedProjectile(ChargedProjectile.ChargeType type, @Positive int count) {
      Objects.requireNonNull(type, "type");
      if (count < 1) {
         throw new IllegalArgumentException("count cannot be zero or negative");
      } else {
         this.type = type;
         this.count = count;
      }
   }
}
