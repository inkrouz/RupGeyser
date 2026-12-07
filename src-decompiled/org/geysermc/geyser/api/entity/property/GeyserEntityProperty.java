package org.geysermc.geyser.api.entity.property;

import org.geysermc.geyser.api.util.Identifier;

public interface GeyserEntityProperty<T> {
   Identifier identifier();

   T defaultValue();
}
