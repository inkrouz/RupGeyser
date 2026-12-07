package org.geysermc.geyser.level.block;

import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.block.custom.property.CustomBlockProperty;
import org.geysermc.geyser.api.block.custom.property.PropertyType;

public record GeyserCustomBlockProperty<T>(@NonNull String name, @NonNull List<T> values, @NonNull PropertyType type) implements CustomBlockProperty<T> {
}
