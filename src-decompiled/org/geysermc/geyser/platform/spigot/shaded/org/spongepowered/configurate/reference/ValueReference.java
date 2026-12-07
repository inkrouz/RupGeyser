package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.reference;

import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.reactive.Publisher;

public interface ValueReference<T, N extends ConfigurationNode> extends Publisher<T> {
   @Nullable
   T get();

   boolean set(@Nullable T value);

   boolean setAndSave(@Nullable T value);

   Publisher<Boolean> setAndSaveAsync(@Nullable T value);

   boolean update(Function<T, ? extends T> action);

   Publisher<Boolean> updateAsync(Function<T, ? extends T> action);

   N node();
}
