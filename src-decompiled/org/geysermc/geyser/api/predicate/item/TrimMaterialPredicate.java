package org.geysermc.geyser.api.predicate.item;

import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.GeyserProvided;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@GeyserProvided
@NonExtendable
public interface TrimMaterialPredicate extends MinecraftPredicate<ItemPredicateContext> {
   Identifier trimMaterial();

   boolean negated();
}
