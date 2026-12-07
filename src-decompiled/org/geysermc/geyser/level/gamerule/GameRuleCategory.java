package org.geysermc.geyser.level.gamerule;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.Style;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextDecoration;
import org.geysermc.geyser.util.MinecraftKey;

public enum GameRuleCategory {
   PLAYER,
   MOBS,
   SPAWNING,
   DROPS,
   UPDATES,
   CHAT,
   MISC;

   public Key id() {
      return MinecraftKey.key(this.name().toLowerCase());
   }

   public Component label() {
      return Component.translatable("gamerule.category." + this.id().namespace() + "." + this.id().value())
         .color(NamedTextColor.YELLOW)
         .style(Style.style(TextDecoration.BOLD));
   }
}
