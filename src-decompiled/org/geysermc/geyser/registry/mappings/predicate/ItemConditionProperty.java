package org.geysermc.geyser.registry.mappings.predicate;

import com.google.gson.JsonElement;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.predicate.item.ItemConditionPredicate;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.util.MappingsUtil;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public enum ItemConditionProperty implements PredicateReader<ItemPredicateContext> {
   BROKEN(ItemConditionPredicate.BROKEN),
   DAMAGED(ItemConditionPredicate.DAMAGED),
   CUSTOM_MODEL_DATA(
      (element, context) -> ItemConditionPredicate.customModelData(MappingsUtil.readOrDefault(element, "index", NodeReader.NON_NEGATIVE_INT, 0, context))
   ),
   HAS_COMPONENT((element, context) -> ItemConditionPredicate.hasComponent(MappingsUtil.readOrThrow(element, "component", NodeReader.IDENTIFIER, context))),
   FISHING_ROD_CAST(ItemConditionPredicate.FISHING_ROD_CAST);

   private final PredicateReader<? super ItemPredicateContext> reader;

   private ItemConditionProperty(MinecraftPredicate<? super ItemPredicateContext> predicate) {
      this((element, s) -> predicate);
   }

   private ItemConditionProperty(PredicateReader<? super ItemPredicateContext> reader) {
      this.reader = reader;
   }

   @Override
   public MinecraftPredicate<? super ItemPredicateContext> read(JsonElement element, String... context) throws InvalidCustomMappingsFileException {
      return this.reader.read(element, context);
   }
}
