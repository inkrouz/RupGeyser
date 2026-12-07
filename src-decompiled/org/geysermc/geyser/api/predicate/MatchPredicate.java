package org.geysermc.geyser.api.predicate;

import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.predicate.context.MinecraftPredicateContext;
import org.geysermc.geyser.api.util.Identifier;

public interface MatchPredicate {
   static MinecraftPredicate<MinecraftPredicateContext> dimension(Identifier dimension) {
      return GeyserApi.api().provider(DimensionPredicate.class, dimension, false);
   }
}
