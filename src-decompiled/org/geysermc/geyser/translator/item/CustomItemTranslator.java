package org.geysermc.geyser.translator.item;

import com.google.common.collect.Multimap;
import java.util.Collection;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.PredicateStrategy;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.item.GeyserCustomMappingData;
import org.geysermc.geyser.item.custom.GeyserItemPredicateContext;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public final class CustomItemTranslator {
   @Nullable
   public static ItemDefinition getCustomItem(GeyserSession session, int stackSize, DataComponents components, ItemMapping mapping) {
      if (components == null) {
         return null;
      } else {
         Multimap<Key, GeyserCustomMappingData> allCustomItems = mapping.getCustomItemDefinitions();
         if (allCustomItems == null) {
            return null;
         } else {
            Key itemModel = components.get(DataComponentTypes.ITEM_MODEL);
            if (itemModel == null) {
               return null;
            } else {
               Collection<GeyserCustomMappingData> customItems = allCustomItems.get(itemModel);
               if (mapping.isContainsV1Mappings() && customItems.isEmpty()) {
                  customItems = allCustomItems.get(mapping.getJavaItem().getComponent(session.getComponentCache(), DataComponentTypes.ITEM_MODEL));
               }

               if (customItems.isEmpty()) {
                  return null;
               } else {
                  ItemPredicateContext context = GeyserItemPredicateContext.create(session, stackSize, components);
                  Object2BooleanMap<MinecraftPredicate<? super ItemPredicateContext>> calculatedPredicates = new Object2BooleanOpenHashMap<>();

                  for (GeyserCustomMappingData customMapping : customItems) {
                     boolean needsOnlyOneMatch = customMapping.definition().predicateStrategy() == PredicateStrategy.OR;
                     boolean allMatch = true;

                     for (MinecraftPredicate<? super ItemPredicateContext> predicate : customMapping.definition().predicates()) {
                        boolean value = calculatedPredicates.computeIfAbsent(predicate, x -> predicate.test(context));
                        if (value) {
                           if (needsOnlyOneMatch) {
                              return customMapping.itemDefinition();
                           }
                        } else {
                           allMatch = false;
                           if (!needsOnlyOneMatch) {
                              break;
                           }
                        }
                     }

                     if (allMatch) {
                        return customMapping.itemDefinition();
                     }
                  }

                  return null;
               }
            }
         }
      }
   }

   private CustomItemTranslator() {
   }
}
