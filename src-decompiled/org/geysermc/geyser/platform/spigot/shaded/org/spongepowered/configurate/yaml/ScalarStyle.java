package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml;

import java.util.EnumMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.DumperOptions;

public enum ScalarStyle {
   DOUBLE_QUOTED(DumperOptions.ScalarStyle.DOUBLE_QUOTED),
   SINGLE_QUOTED(DumperOptions.ScalarStyle.SINGLE_QUOTED),
   UNQUOTED(DumperOptions.ScalarStyle.PLAIN),
   FOLDED(DumperOptions.ScalarStyle.FOLDED),
   LITERAL(DumperOptions.ScalarStyle.LITERAL);

   private static final Map<DumperOptions.ScalarStyle, ScalarStyle> BY_SNAKE = new EnumMap<>(DumperOptions.ScalarStyle.class);
   private final DumperOptions.ScalarStyle snake;

   private ScalarStyle(final DumperOptions.ScalarStyle snake) {
      this.snake = snake;
   }

   static DumperOptions.ScalarStyle asSnakeYaml(@Nullable final ScalarStyle style, @Nullable final DumperOptions.ScalarStyle fallback) {
      if (style != null) {
         return style.snake;
      } else {
         return fallback != null ? fallback : DumperOptions.ScalarStyle.PLAIN;
      }
   }

   static ScalarStyle fromSnakeYaml(final DumperOptions.ScalarStyle style) {
      return BY_SNAKE.getOrDefault(style, UNQUOTED);
   }

   static {
      for (ScalarStyle style : values()) {
         BY_SNAKE.put(style.snake, style);
      }
   }
}
