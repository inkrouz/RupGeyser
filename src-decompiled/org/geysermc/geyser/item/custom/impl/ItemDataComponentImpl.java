package org.geysermc.geyser.item.custom.impl;

import java.util.function.Predicate;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.impl.GeyserCoreProvided;

@GeyserCoreProvided
public record ItemDataComponentImpl<T>(Identifier identifier, Predicate<T> validator, boolean vanilla) implements ItemDataComponent<T> {
   public boolean validate(T value) {
      return this.validator.test(value);
   }
}
