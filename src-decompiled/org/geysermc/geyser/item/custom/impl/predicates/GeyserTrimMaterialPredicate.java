package org.geysermc.geyser.item.custom.impl.predicates;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.predicate.item.TrimMaterialPredicate;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.impl.GeyserCoreProvided;

@GeyserCoreProvided
public record GeyserTrimMaterialPredicate(@NonNull Identifier trimMaterial, boolean negated) implements TrimMaterialPredicate {
   public GeyserTrimMaterialPredicate(@NonNull Identifier trimMaterial, boolean negated) {
      Objects.requireNonNull(trimMaterial, "trim material cannot be null");
      this.trimMaterial = trimMaterial;
      this.negated = negated;
   }

   public boolean test(ItemPredicateContext context) {
      return this.negated != Objects.equals(context.trimMaterial(), this.trimMaterial);
   }

   @NonNull
   @Override
   public MinecraftPredicate<ItemPredicateContext> negate() {
      return new GeyserTrimMaterialPredicate(this.trimMaterial, !this.negated);
   }
}
