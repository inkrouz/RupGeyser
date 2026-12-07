package org.geysermc.geyser.api.predicate.item;

import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.GeyserProvided;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface CustomModelDataPredicate {
   @GeyserProvided
   @NonExtendable
   public interface FlagPredicate extends MinecraftPredicate<ItemPredicateContext> {
      @NonNegative
      int index();

      boolean negated();
   }

   @GeyserProvided
   @NonExtendable
   public interface StringPredicate extends MinecraftPredicate<ItemPredicateContext> {
      @Nullable
      String string();

      @NonNegative
      int index();

      boolean negated();
   }
}
