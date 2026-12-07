package org.geysermc.geyser.api.predicate.item;

import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ChargedProjectile;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.GeyserProvided;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@GeyserProvided
@NonExtendable
public interface ChargeTypePredicate extends MinecraftPredicate<ItemPredicateContext> {
   ChargedProjectile.ChargeType type();

   boolean negated();
}
