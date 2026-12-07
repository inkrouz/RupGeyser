package org.geysermc.geyser.api.predicate;

import java.util.Objects;
import java.util.function.Predicate;
import org.geysermc.geyser.api.predicate.context.MinecraftPredicateContext;

@FunctionalInterface
public interface MinecraftPredicate<C extends MinecraftPredicateContext> extends Predicate<C> {
   default MinecraftPredicate<C> and(Predicate<? super C> other) {
      Objects.requireNonNull(other);
      return context -> this.test((C)context) && other.test((C)context);
   }

   default MinecraftPredicate<C> negate() {
      return context -> !this.test((C)context);
   }

   default MinecraftPredicate<C> or(Predicate<? super C> other) {
      Objects.requireNonNull(other);
      return context -> this.test((C)context) || other.test((C)context);
   }
}
