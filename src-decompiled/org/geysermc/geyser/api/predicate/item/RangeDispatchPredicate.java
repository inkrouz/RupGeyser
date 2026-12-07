package org.geysermc.geyser.api.predicate.item;

import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.GeyserProvided;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@GeyserProvided
@NonExtendable
public interface RangeDispatchPredicate extends MinecraftPredicate<ItemPredicateContext> {
   RangeDispatchPredicate.Property property();

   double threshold();

   @NonNegative
   int index();

   boolean normalized();

   boolean negated();

   public static enum Property {
      BUNDLE_FULLNESS,
      DAMAGE,
      COUNT,
      CUSTOM_MODEL_DATA;
   }
}
