package org.geysermc.geyser.platform.spigot.world;

import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.level.block.BlockStateValues;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.world.manager.GeyserSpigotWorldManager;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.PistonCache;
import org.geysermc.geyser.translator.level.block.entity.PistonBlockEntity;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.PistonValueType;

public class GeyserPistonListener implements Listener {
   private final GeyserImpl geyser;
   private final GeyserSpigotWorldManager worldManager;

   public GeyserPistonListener(GeyserImpl geyser, GeyserSpigotWorldManager worldManager) {
      this.geyser = geyser;
      this.worldManager = worldManager;
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onPistonExtend(BlockPistonExtendEvent event) {
      this.onPistonAction(event);
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onPistonRetract(BlockPistonRetractEvent event) {
      this.onPistonAction(event);
   }

   private void onPistonAction(BlockPistonEvent event) {
      if (!event.isCancelled()) {
         World world = event.getBlock().getWorld();
         boolean isExtend = event instanceof BlockPistonExtendEvent;
         Location location = event.getBlock().getLocation();
         Vector3i position = this.getVector(location);
         PistonValueType type = isExtend ? PistonValueType.PUSHING : PistonValueType.PULLING;
         boolean sticky = event.isSticky();
         Object2ObjectMap<Vector3i, BlockState> attachedBlocks = new Object2ObjectArrayMap<>();
         boolean blocksFilled = false;

         for (Entry<UUID, GeyserSession> entry : this.geyser.getSessionManager().getSessions().entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null && player.getWorld().equals(world)) {
               GeyserSession session = entry.getValue();
               int dX = Math.abs(location.getBlockX() - player.getLocation().getBlockX()) >> 4;
               int dZ = Math.abs(location.getBlockZ() - player.getLocation().getBlockZ()) >> 4;
               if (dX * dX + dZ * dZ <= session.getServerRenderDistance() * session.getServerRenderDistance()) {
                  if (!blocksFilled) {
                     for (Block block : isExtend ? ((BlockPistonExtendEvent)event).getBlocks() : ((BlockPistonRetractEvent)event).getBlocks()) {
                        Location attachedLocation = block.getLocation();
                        BlockState state = BlockState.of(this.worldManager.getBlockNetworkId(block));
                        if (BlockStateValues.canPistonMoveBlock(state, isExtend)) {
                           attachedBlocks.put(this.getVector(attachedLocation), state);
                        }
                     }

                     blocksFilled = true;
                  }

                  int pistonBlockId = this.worldManager.getBlockNetworkId(event.getBlock());
                  Direction orientation = BlockState.of(pistonBlockId).getValue(Properties.FACING);
                  session.executeInEventLoop(
                     () -> {
                        PistonCache pistonCache = session.getPistonCache();
                        PistonBlockEntity blockEntity = pistonCache.getPistons()
                           .computeIfAbsent(position, pos -> new PistonBlockEntity(session, position, orientation, sticky, !isExtend));
                        blockEntity.setAction(type, attachedBlocks);
                     }
                  );
               }
            }
         }
      }
   }

   private Vector3i getVector(Location location) {
      return Vector3i.from(location.getX(), location.getY(), location.getZ());
   }
}
