package org.geysermc.geyser.registry.mappings.predicate;

import com.google.gson.JsonElement;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.MinecraftPredicateContext;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;

@FunctionalInterface
public interface PredicateReader<C extends MinecraftPredicateContext> {
   MinecraftPredicate<? super C> read(JsonElement element, String... context) throws InvalidCustomMappingsFileException;
}
