package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.chat;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

record ChatTypeImpl(Key key) implements ChatType {
   static record BoundImpl(ChatType type, Component name, @Nullable Component target) implements ChatType.Bound {
   }
}
