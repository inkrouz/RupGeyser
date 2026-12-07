package org.geysermc.geyser.registry.mappings.definition;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashSet;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.CustomItemBedrockOptions;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.components.DataComponentReaders;
import org.geysermc.geyser.registry.mappings.predicate.ItemConditionProperty;
import org.geysermc.geyser.registry.mappings.predicate.ItemMatchProperty;
import org.geysermc.geyser.registry.mappings.predicate.ItemRangeDispatchProperty;
import org.geysermc.geyser.registry.mappings.util.MappingsUtil;
import org.geysermc.geyser.registry.mappings.util.NodeReader;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.DefaultComponentSerializer;

public class SingleDefinitionReader implements ItemDefinitionReader {
   @Override
   public void readDefinition(JsonElement data, Identifier vanillaItem, Identifier parentModel, BiConsumer<Identifier, CustomItemDefinition> consumer) throws InvalidCustomMappingsFileException {
      Identifier bedrockIdentifier = ItemDefinitionReader.readBedrockIdentifier(data, "single item definition");
      String context = "item definition (bedrock identifier=" + bedrockIdentifier + ")";
      Identifier model = MappingsUtil.readOrDefault(data, "model", NodeReader.IDENTIFIER, parentModel, context);
      if (model == null) {
         throw new InvalidCustomMappingsFileException("reading item model", "no model present", context);
      } else {
         CustomItemDefinition.Builder builder = CustomItemDefinition.builder(bedrockIdentifier, model);
         readDefinitionBase(builder, data, context);
         consumer.accept(vanillaItem, builder.build());
      }
   }

   public static void readDefinitionBase(CustomItemDefinition.Builder builder, JsonElement data, String context) throws InvalidCustomMappingsFileException {
      MappingsUtil.readIfPresent(data, "priority", builder::priority, NodeReader.INT, context);
      JsonObject definition = data.getAsJsonObject();
      JsonElement displayName = definition.get("display_name");
      if (displayName != null) {
         try {
            builder.displayName(
               MessageTranslator.convertMessage(DefaultComponentSerializer.get().deserializeFromTree(displayName), GeyserLocale.getDefaultLocale())
            );
         } catch (Exception var6) {
            throw new InvalidCustomMappingsFileException("reading display name", "error while reading: " + var6.getMessage(), context);
         }
      }

      readPredicates(builder, definition, context);
      readBedrockOptions(builder, definition, context);
      readComponents(builder, definition, context);
   }

   private static void readPredicates(CustomItemDefinition.Builder builder, JsonObject definition, String context) throws InvalidCustomMappingsFileException {
      MappingsUtil.readIfPresent(definition, "predicate_strategy", builder::predicateStrategy, NodeReader.PREDICATE_STRATEGY, context);
      JsonElement predicates = definition.get("predicate");
      if (predicates != null) {
         if (predicates.isJsonObject()) {
            readPredicate(builder, predicates, context);
         } else {
            if (!predicates.isJsonArray()) {
               throw new InvalidCustomMappingsFileException("reading predicates", "expected predicate key to be a list of predicates or a predicate", context);
            }

            for (JsonElement predicate : predicates.getAsJsonArray()) {
               readPredicate(builder, predicate, context);
            }
         }
      }
   }

   private static void readPredicate(CustomItemDefinition.Builder builder, @NonNull JsonElement element, String baseContext) throws InvalidCustomMappingsFileException {
      String type = MappingsUtil.readOrThrow(element, "type", NodeReader.NON_EMPTY_STRING, "predicate", baseContext);
      String[] context = new String[]{type + " predicate", baseContext};
      switch (type) {
         case "condition":
            ItemConditionProperty conditionProperty = MappingsUtil.readOrThrow(element, "property", NodeReader.ITEM_CONDITION_PROPERTY, context);
            boolean expected = MappingsUtil.readOrDefault(element, "expected", NodeReader.BOOLEAN, true, context);
            MinecraftPredicate<? super ItemPredicateContext> predicate = conditionProperty.read(element, context);
            if (!expected) {
               predicate = predicate.negate();
            }

            builder.predicate(predicate);
            break;
         case "match":
            ItemMatchProperty matchProperty = MappingsUtil.readOrThrow(element, "property", NodeReader.ITEM_MATCH_PROPERTY, context);
            builder.predicate(matchProperty.read(element, context));
            break;
         case "range_dispatch":
            ItemRangeDispatchProperty rangeDispatchProperty = MappingsUtil.readOrThrow(element, "property", NodeReader.ITEM_RANGE_DISPATCH_PROPERTY, context);
            builder.predicate(rangeDispatchProperty.read(element, context));
            break;
         default:
            throw new InvalidCustomMappingsFileException("reading predicate", "unknown predicate type " + type, context);
      }
   }

   private static void readBedrockOptions(CustomItemDefinition.Builder definitionBuilder, JsonObject definition, String baseContext) throws InvalidCustomMappingsFileException {
      CustomItemBedrockOptions.Builder builder = CustomItemBedrockOptions.builder();
      JsonElement bedrockOptions = definition.get("bedrock_options");
      if (bedrockOptions != null) {
         String[] context = new String[]{"bedrock options", baseContext};
         MappingsUtil.readIfPresent(bedrockOptions, "icon", builder::icon, NodeReader.NON_EMPTY_STRING, context);
         MappingsUtil.readIfPresent(bedrockOptions, "allow_offhand", builder::allowOffhand, NodeReader.BOOLEAN, context);
         MappingsUtil.readIfPresent(bedrockOptions, "display_handheld", builder::displayHandheld, NodeReader.BOOLEAN, context);
         MappingsUtil.readIfPresent(bedrockOptions, "protection_value", builder::protectionValue, NodeReader.NON_NEGATIVE_INT, context);
         MappingsUtil.readIfPresent(bedrockOptions, "creative_category", builder::creativeCategory, NodeReader.CREATIVE_CATEGORY, context);
         MappingsUtil.readIfPresent(bedrockOptions, "creative_group", builder::creativeGroup, NodeReader.NON_EMPTY_STRING, context);
         MappingsUtil.readArrayIfPresent(bedrockOptions, "tags", tags -> builder.tags(new HashSet<>(tags)), NodeReader.IDENTIFIER, context);
         definitionBuilder.bedrockOptions(builder);
      }
   }

   private static void readComponents(CustomItemDefinition.Builder builder, JsonObject definition, String context) throws InvalidCustomMappingsFileException {
      JsonElement componentsElement = definition.get("components");
      if (componentsElement != null) {
         if (!(componentsElement instanceof JsonObject components)) {
            throw new InvalidCustomMappingsFileException("reading components", "components key must be an object", context);
         }

         for (Entry<String, JsonElement> entry : components.entrySet()) {
            DataComponentReaders.readDataComponent(builder, entry.getKey(), entry.getValue(), context);
         }
      }
   }
}
