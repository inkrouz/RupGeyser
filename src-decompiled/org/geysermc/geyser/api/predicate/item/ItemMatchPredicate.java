package org.geysermc.geyser.api.predicate.item;

import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.predicate.MatchPredicate;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ChargedProjectile;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface ItemMatchPredicate extends MatchPredicate {
   static MinecraftPredicate<ItemPredicateContext> chargeType(ChargedProjectile.ChargeType type) {
      return GeyserApi.api().provider(ChargeTypePredicate.class, type);
   }

   static MinecraftPredicate<ItemPredicateContext> trimMaterial(Identifier material) {
      return GeyserApi.api().provider(TrimMaterialPredicate.class, material);
   }

   static MinecraftPredicate<ItemPredicateContext> customModelData(@NonNegative int index, @Nullable String string) {
      return GeyserApi.api().provider(CustomModelDataPredicate.StringPredicate.class, string, index);
   }
}
