package org.geysermc.geyser.api.item.custom.v2.component.geyser;

import java.util.function.Predicate;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.util.Unit;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface GeyserItemDataComponents {
   ItemDataComponent<GeyserChargeable> CHARGEABLE = createGeyser("chargeable");
   ItemDataComponent<Integer> ATTACK_DAMAGE = createGeyser("attack_damage", i -> i >= 0);
   ItemDataComponent<GeyserBlockPlacer> BLOCK_PLACER = createGeyser("block_placer");
   ItemDataComponent<GeyserThrowableComponent> THROWABLE = createGeyser("throwable");
   ItemDataComponent<Unit> PROJECTILE = createGeyser("projectile");
   ItemDataComponent<Unit> ENTITY_PLACER = createGeyser("entity_placer");

   private static <T> ItemDataComponent<T> createGeyser(String id) {
      return createGeyser(id, t -> true);
   }

   private static <T> ItemDataComponent<T> createGeyser(String id, Predicate<T> predicate) {
      return GeyserApi.api().provider(ItemDataComponent.class, Identifier.of("geysermc", id), predicate, false);
   }
}
