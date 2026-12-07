package org.geysermc.geyser.item.components.resolvable;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

@FunctionalInterface
public interface ResolvableComponentGetter {
   ResolvableComponentGetter EMPTY = item -> null;

   @Nullable
   DataComponents getResolvedComponents(Item item);
}
