package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text;

public sealed interface VirtualComponent extends TextComponent permits VirtualComponentImpl {
   Class<?> contextType();

   VirtualComponentRenderer<?> renderer();
}
