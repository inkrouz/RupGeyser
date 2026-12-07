package org.geysermc.geyser.adapters.spigot.v1_17_R1;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.IBlockData;
import net.minecraft.world.level.chunk.Chunk;
import net.minecraft.world.level.chunk.ChunkSection;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_17_R1.CraftWorld;
import org.geysermc.geyser.adapters.spigot.SpigotWorldAdapter;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;

public class WorldAdapter_v1_17_R1 extends SpigotWorldAdapter {
   public int getBlockAt(World world, int x, int y, int z) {
      if (y < world.getMinHeight()) {
         return 0;
      } else {
         Chunk chunk = ((CraftWorld)world).getHandle().getChunkIfLoaded(x >> 4, z >> 4);
         if (chunk == null) {
            return 0;
         } else {
            int worldOffset = world.getMinHeight() >> 4;
            int chunkOffset = (y >> 4) - worldOffset;
            if (chunkOffset < chunk.getSections().length) {
               ChunkSection section = chunk.getSections()[chunkOffset];
               if (!ChunkSection.a(section)) {
                  return Block.getCombinedId(section.getType(x & 15, y & 15, z & 15));
               }
            }

            return 0;
         }
      }
   }

   @Override
   public IntList getAllBlockStates() {
      IntList blockStates = new IntArrayList();

      for (IBlockData block : Block.p) {
         blockStates.add(Block.getCombinedId(block));
      }

      return blockStates;
   }
}
