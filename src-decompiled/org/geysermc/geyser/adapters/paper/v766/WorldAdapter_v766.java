package org.geysermc.geyser.adapters.paper.v766;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.geysermc.geyser.adapters.paper.PaperWorldAdapter;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;

public class WorldAdapter_v766 extends PaperWorldAdapter {
   public int getBlockAt(World world, int x, int y, int z) {
      if (y < world.getMinHeight()) {
         return 0;
      } else {
         LevelChunk chunk = ((CraftWorld)world).getHandle().getChunkIfLoaded(x >> 4, z >> 4);
         if (chunk == null) {
            return 0;
         } else {
            int worldOffset = world.getMinHeight() >> 4;
            int chunkOffset = (y >> 4) - worldOffset;
            if (chunkOffset < chunk.getSections().length) {
               LevelChunkSection section = chunk.getSections()[chunkOffset];
               if (section != null && !section.hasOnlyAir()) {
                  return Block.getId(section.getBlockState(x & 15, y & 15, z & 15));
               }
            }

            return 0;
         }
      }
   }

   @Override
   public IntList getAllBlockStates() {
      IntList blockStates = new IntArrayList();

      for (BlockState block : Block.BLOCK_STATE_REGISTRY) {
         blockStates.add(Block.getId(block));
      }

      return blockStates;
   }

   @Override
   public String[] getBiomeSuggestions(boolean tags) {
      Registry<Biome> registry = (Registry<Biome>)MinecraftServer.getServer().registryAccess().registry(Registries.BIOME).orElseThrow();
      if (!tags) {
         return this.getBiomes(registry).toArray(String[]::new);
      } else {
         List<String> keys = new ArrayList<>(registry.getTagNames().map(tag -> "#" + tag.location()).toList());
         keys.addAll(this.getBiomes(registry).toList());
         return keys.toArray(new String[0]);
      }
   }

   private Stream<String> getBiomes(Registry<Biome> registry) {
      return registry.keySet().stream().map(ResourceLocation::toString);
   }
}
