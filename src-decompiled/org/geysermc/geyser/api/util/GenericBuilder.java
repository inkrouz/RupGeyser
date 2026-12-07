package org.geysermc.geyser.api.util;

import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public interface GenericBuilder<T> {
   T build();
}
