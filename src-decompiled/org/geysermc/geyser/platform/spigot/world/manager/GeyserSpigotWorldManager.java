package org.geysermc.geyser.platform.spigot.world.manager;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.DecoratedPot;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.erosion.bukkit.BukkitUtils;
import org.geysermc.erosion.bukkit.SchedulerUtils;
import org.geysermc.geyser.level.WorldManager;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;

public class GeyserSpigotWorldManager extends WorldManager {
   private final Plugin plugin;

   public GeyserSpigotWorldManager(Plugin plugin) {
      this.plugin = plugin;
   }

   @Override
   public int getBlockAt(GeyserSession session, int x, int y, int z) {
      Player bukkitPlayer;
      if ((bukkitPlayer = Bukkit.getPlayer(session.getPlayerEntity().getUsername())) == null) {
         return 0;
      } else {
         World world = bukkitPlayer.getWorld();
         return !world.isChunkLoaded(x >> 4, z >> 4) ? 0 : this.getBlockNetworkId(world.getBlockAt(x, y, z));
      }
   }

   public int getBlockNetworkId(Block block) {
      if (SchedulerUtils.FOLIA && !Bukkit.isOwnedByCurrentRegion(block)) {
         CompletableFuture<String> blockData = new CompletableFuture<>();
         Bukkit.getRegionScheduler().execute(this.plugin, block.getLocation(), () -> blockData.complete(block.getBlockData().getAsString()));
         return BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID.getOrDefault(blockData.join(), Integer.valueOf(0));
      } else {
         return BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID.getOrDefault(block.getBlockData().getAsString(), Integer.valueOf(0));
      }
   }

   @Override
   public boolean hasOwnChunkCache() {
      return true;
   }

   @Override
   public GameMode getDefaultGameMode(GeyserSession session) {
      return GameMode.byId(Bukkit.getDefaultGameMode().ordinal());
   }

   @Override
   public void getDecoratedPotData(GeyserSession session, Vector3i pos, Consumer<List<String>> apply) {
      Player bukkitPlayer;
      if ((bukkitPlayer = Bukkit.getPlayer(session.getPlayerEntity().uuid())) != null) {
         Block block = bukkitPlayer.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
         SchedulerUtils.runTask(this.plugin, () -> {
            if (BukkitUtils.getBlockState(block) instanceof DecoratedPot pot) {
               apply.accept(pot.getShards().stream().map(material -> material.getKey().toString()).toList());
            }
         }, block);
      }
   }

   public boolean isLegacy() {
      return false;
   }
}
