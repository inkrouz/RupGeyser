package org.geysermc.geyser.adapters.spigot.v1_18_R1;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.IBlockData;
import net.minecraft.world.level.chunk.Chunk;
import net.minecraft.world.level.chunk.ChunkSection;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_18_R1.CraftWorld;
import org.geysermc.geyser.adapters.spigot.SpigotWorldAdapter;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;

public class WorldAdapter_v1_18_R1 extends SpigotWorldAdapter {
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
            if (chunkOffset < chunk.d().length) {
               ChunkSection section = chunk.d()[chunkOffset];
               if (section != null && !section.c()) {
                  return Block.i(section.a(x & 15, y & 15, z & 15));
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
         blockStates.add(Block.i(block));
      }

      return blockStates;
   }
}
