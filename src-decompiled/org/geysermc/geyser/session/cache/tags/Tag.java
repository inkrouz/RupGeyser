package org.geysermc.geyser.session.cache.tags;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;

public record Tag<T>(JavaRegistryKey<T> registry, Key tag) {
}
