package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.DumperOptions;

public enum NodeStyle {
   BLOCK(DumperOptions.FlowStyle.BLOCK),
   FLOW(DumperOptions.FlowStyle.FLOW);

   private final DumperOptions.FlowStyle snake;

   private NodeStyle(final DumperOptions.FlowStyle snake) {
      this.snake = snake;
   }

   static DumperOptions.FlowStyle asSnakeYaml(@Nullable final NodeStyle style) {
      return style == null ? DumperOptions.FlowStyle.AUTO : style.snake;
   }

   @Nullable
   static NodeStyle fromSnakeYaml(final DumperOptions.FlowStyle style) {
      switch (style) {
         case AUTO:
            return null;
         case BLOCK:
            return BLOCK;
         case FLOW:
            return FLOW;
         default:
            throw new IllegalArgumentException("Unknown style " + style);
      }
   }
}
