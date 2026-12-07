package org.geysermc.geyser.api.predicate.item;

import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ItemRangeDispatchPredicate {
   @Deprecated(
      since = "2.9.4"
   )
   static MinecraftPredicate<ItemPredicateContext> bundleFullness(int threshold) {
      return bundleFullness((double)threshold);
   }

   static MinecraftPredicate<ItemPredicateContext> bundleFullness(double threshold) {
      return GeyserApi.api().provider(RangeDispatchPredicate.class, RangeDispatchPredicate.Property.BUNDLE_FULLNESS, threshold);
   }

   static MinecraftPredicate<ItemPredicateContext> damage(int threshold) {
      return GeyserApi.api().provider(RangeDispatchPredicate.class, RangeDispatchPredicate.Property.DAMAGE, threshold);
   }

   static MinecraftPredicate<ItemPredicateContext> normalizedDamage(double threshold) {
      return GeyserApi.api().provider(RangeDispatchPredicate.class, RangeDispatchPredicate.Property.DAMAGE, threshold, true);
   }

   static MinecraftPredicate<ItemPredicateContext> count(int threshold) {
      return GeyserApi.api().provider(RangeDispatchPredicate.class, RangeDispatchPredicate.Property.COUNT, threshold);
   }

   static MinecraftPredicate<ItemPredicateContext> normalizedCount(double threshold) {
      return GeyserApi.api().provider(RangeDispatchPredicate.class, RangeDispatchPredicate.Property.COUNT, threshold, true);
   }

   static MinecraftPredicate<ItemPredicateContext> legacyCustomModelData(int data) {
      return GeyserApi.api().provider(RangeDispatchPredicate.class, RangeDispatchPredicate.Property.CUSTOM_MODEL_DATA, data);
   }

   static MinecraftPredicate<ItemPredicateContext> customModelData(@NonNegative int index, float data) {
      return GeyserApi.api().provider(RangeDispatchPredicate.class, RangeDispatchPredicate.Property.CUSTOM_MODEL_DATA, data, index);
   }
}
