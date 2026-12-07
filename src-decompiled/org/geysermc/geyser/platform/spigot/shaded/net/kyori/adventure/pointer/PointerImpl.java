package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.pointer;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;

record PointerImpl<T>(Class<T> type, Key key) implements Pointer<T> {
}
