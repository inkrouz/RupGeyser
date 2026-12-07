package org.geysermc.geyser.api.entity.property;

import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface BatchPropertyUpdater {
   <T> void update(GeyserEntityProperty<T> property, @Nullable T value);
}
