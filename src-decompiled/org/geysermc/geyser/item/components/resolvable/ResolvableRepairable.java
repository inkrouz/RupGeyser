package org.geysermc.geyser.item.components.resolvable;

import org.geysermc.geyser.api.item.custom.v2.component.java.JavaRepairable;
import org.geysermc.geyser.impl.HoldersImpl;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryProvider;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;

public record ResolvableRepairable(JavaRepairable repairable) implements ResolvableComponent<HolderSet> {
   @Override
   public DataComponentType<HolderSet> type() {
      return DataComponentTypes.REPAIRABLE;
   }

   public HolderSet resolve(JavaRegistryProvider registries) {
      return ((HoldersImpl)this.repairable.items()).toHolderSet(registries, JavaRegistries.ITEM);
   }
}
