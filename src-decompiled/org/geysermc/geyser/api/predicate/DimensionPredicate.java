package org.geysermc.geyser.api.predicate;

import org.geysermc.geyser.api.predicate.context.MinecraftPredicateContext;
import org.geysermc.geyser.api.util.GeyserProvided;
import org.geysermc.geyser.api.util.Identifier;

@GeyserProvided
public interface DimensionPredicate extends MinecraftPredicate<MinecraftPredicateContext> {
   Identifier dimension();

   boolean negated();
}
