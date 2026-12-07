package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util;

import org.jetbrains.annotations.Contract;

public interface Buildable<B> {
   @Contract(
      value = "-> new",
      pure = true
   )
   B toBuilder();
}
