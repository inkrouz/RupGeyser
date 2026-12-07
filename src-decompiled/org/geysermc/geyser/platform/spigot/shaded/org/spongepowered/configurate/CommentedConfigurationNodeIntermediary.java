package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate;

import org.checkerframework.checker.nullness.qual.Nullable;

public interface CommentedConfigurationNodeIntermediary<N extends CommentedConfigurationNodeIntermediary<N>> extends ScopedConfigurationNode<N> {
   @Nullable
   String comment();

   N comment(@Nullable String comment);

   N commentIfAbsent(String comment);
}
