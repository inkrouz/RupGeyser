package org.geysermc.geyser.platform.spigot.world.manager;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.geysermc.geyser.adapters.WorldAdapter;
import org.geysermc.geyser.adapters.paper.PaperAdapters;
import org.geysermc.geyser.adapters.spigot.SpigotAdapters;
import org.geysermc.geyser.session.GeyserSession;

public class GeyserSpigotNativeWorldManager extends GeyserSpigotWorldManager {
   protected final WorldAdapter<World> adapter;

   public GeyserSpigotNativeWorldManager(Plugin plugin, boolean isPaper) {
      super(plugin);
      if (isPaper) {
         this.adapter = PaperAdapters.getWorldAdapter();
      } else {
         this.adapter = SpigotAdapters.getWorldAdapter();
      }
   }

   @Override
   public int getBlockAt(GeyserSession session, int x, int y, int z) {
      Player player = Bukkit.getPlayer(session.getPlayerEntity().getUsername());
      return player == null ? 0 : this.adapter.getBlockAt(player.getWorld(), x, y, z);
   }

   @Override
   public String[] getBiomeIdentifiers(boolean withTags) {
      return this.adapter.getBiomeSuggestions(withTags);
   }
}
