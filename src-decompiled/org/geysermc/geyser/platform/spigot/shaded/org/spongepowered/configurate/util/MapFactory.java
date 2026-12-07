package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.util;

import java.util.Map;

@FunctionalInterface
public interface MapFactory {
   <K, V> Map<K, V> create();
}
