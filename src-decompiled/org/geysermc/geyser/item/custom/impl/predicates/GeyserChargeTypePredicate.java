package org.geysermc.geyser.item.custom.impl.predicates;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ChargedProjectile;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.predicate.item.ChargeTypePredicate;
import org.geysermc.geyser.impl.GeyserCoreProvided;

@GeyserCoreProvided
public record GeyserChargeTypePredicate(ChargedProjectile.ChargeType type, boolean negated) implements ChargeTypePredicate {
   public GeyserChargeTypePredicate(ChargedProjectile.ChargeType type, boolean negated) {
      Objects.requireNonNull(type, "charge type cannot be null");
      this.type = type;
      this.negated = negated;
   }

   public boolean test(ItemPredicateContext context) {
      return this.negated != context.chargedProjectiles().stream().anyMatch(projectile -> projectile.type() == this.type);
   }

   @NonNull
   @Override
   public MinecraftPredicate<ItemPredicateContext> negate() {
      return new GeyserChargeTypePredicate(this.type, !this.negated);
   }
}
