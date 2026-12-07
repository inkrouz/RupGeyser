package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.flattener;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.Style;

@FunctionalInterface
public interface FlattenerListener {
   default void pushStyle(final Style style) {
   }

   void component(final String text);

   default boolean shouldContinue() {
      return true;
   }

   default void popStyle(final Style style) {
   }
}
