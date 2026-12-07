package org.geysermc.geyser.api.item.custom.v2.component;

import java.util.function.Predicate;
import org.geysermc.geyser.api.util.GeyserProvided;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@GeyserProvided
@NonExtendable
public interface ItemDataComponent<T> {
   Identifier identifier();

   Predicate<T> validator();

   boolean vanilla();
}
