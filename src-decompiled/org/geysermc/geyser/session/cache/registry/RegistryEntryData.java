package org.geysermc.geyser.session.cache.registry;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;

public record RegistryEntryData<T>(int id, Key key, T data) {
}
