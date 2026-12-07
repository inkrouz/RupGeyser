package org.geysermc.geyser.impl;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.predicate.DimensionPredicate;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.MinecraftPredicateContext;
import org.geysermc.geyser.api.util.Identifier;

@GeyserCoreProvided
public record GeyserDimensionPredicate(@NonNull Identifier dimension, boolean negated) implements DimensionPredicate {
   public GeyserDimensionPredicate(@NonNull Identifier dimension, boolean negated) {
      Objects.requireNonNull(dimension, "dimension cannot be null");
      this.dimension = dimension;
      this.negated = negated;
   }

   public boolean test(MinecraftPredicateContext context) {
      return this.negated != Objects.equals(context.dimension(), this.dimension);
   }

   @NonNull
   @Override
   public MinecraftPredicate<MinecraftPredicateContext> negate() {
      return new GeyserDimensionPredicate(this.dimension, !this.negated);
   }
}
