package org.geysermc.geyser.platform.spigot.command;

import java.util.UUID;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.RemoteConsoleCommandSender;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.PaperAdventure;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.geysermc.geyser.text.GeyserLocale;

public class SpigotCommandSource implements GeyserCommandSource {
   private final CommandSender handle;

   public SpigotCommandSource(CommandSender handle) {
      this.handle = handle;
      GeyserLocale.loadGeyserLocale(this.locale());
   }

   @Override
   public String name() {
      return this.handle.getName();
   }

   @Override
   public void sendMessage(@NonNull String message) {
      this.handle.sendMessage(message);
   }

   @Override
   public void sendMessage(Component message) {
      if (PaperAdventure.canSendMessageUsingComponent()) {
         PaperAdventure.sendMessage(this.handle, message);
      } else {
         this.handle.spigot().sendMessage(ComponentSerializer.parse(GsonComponentSerializer.gson().serialize(message)));
      }
   }

   @Override
   public Object handle() {
      return this.handle;
   }

   @Override
   public boolean isConsole() {
      return this.handle instanceof ConsoleCommandSender || this.handle instanceof RemoteConsoleCommandSender;
   }

   @Nullable
   @Override
   public UUID playerUuid() {
      return this.handle instanceof Player player ? player.getUniqueId() : null;
   }

   @Override
   public String locale() {
      return this.handle instanceof Player player ? player.getLocale() : GeyserLocale.getDefaultLocale();
   }

   @Override
   public boolean hasPermission(String permission) {
      return permission.isBlank() || this.handle.hasPermission(permission);
   }
}
