package org.geysermc.geyser.api.predicate.item;

import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ItemConditionPredicate {
   MinecraftPredicate<ItemPredicateContext> UNBREAKABLE = ItemPredicateContext::unbreakable;
   MinecraftPredicate<ItemPredicateContext> DAMAGEABLE = context -> !context.unbreakable() && context.maxDamage() > 0;
   MinecraftPredicate<ItemPredicateContext> BROKEN = DAMAGEABLE.and(context -> context.damage() >= context.maxDamage() - 1);
   MinecraftPredicate<ItemPredicateContext> DAMAGED = DAMAGEABLE.and(context -> context.damage() >= 0);
   MinecraftPredicate<ItemPredicateContext> FISHING_ROD_CAST = ItemPredicateContext::hasFishingRodCast;

   static MinecraftPredicate<ItemPredicateContext> customModelData(@NonNegative int index) {
      return GeyserApi.api().provider(CustomModelDataPredicate.FlagPredicate.class, index);
   }

   static MinecraftPredicate<ItemPredicateContext> hasComponent(Identifier component) {
      return GeyserApi.api().provider(HasComponentPredicate.class, component);
   }
}
