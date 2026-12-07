package org.geysermc.geyser.item.custom.impl.predicates;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.predicate.item.HasComponentPredicate;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.impl.GeyserCoreProvided;

@GeyserCoreProvided
public record GeyserHasComponentPredicate(@NonNull Identifier component, boolean negated) implements HasComponentPredicate {
   public GeyserHasComponentPredicate(@NonNull Identifier component, boolean negated) {
      Objects.requireNonNull(component, "component identifier cannot be null");
      this.component = component;
      this.negated = negated;
   }

   public boolean test(ItemPredicateContext context) {
      return this.negated != context.components().contains(this.component);
   }

   @NonNull
   @Override
   public MinecraftPredicate<ItemPredicateContext> negate() {
      return new GeyserHasComponentPredicate(this.component, !this.negated);
   }
}
