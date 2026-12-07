package org.geysermc.geyser.api.predicate.context.item;

import java.util.List;
import org.geysermc.geyser.api.predicate.context.MinecraftPredicateContext;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface ItemPredicateContext extends MinecraftPredicateContext {
   int count();

   int maxStackSize();

   int damage();

   int maxDamage();

   boolean hasFishingRodCast();

   boolean unbreakable();

   float bundleFullness();

   @Nullable
   Identifier trimMaterial();

   List<ChargedProjectile> chargedProjectiles();

   List<Identifier> components();

   boolean customModelDataFlag(int index);

   @Nullable
   String customModelDataString(int index);

   float customModelDataFloat(int index);
}
