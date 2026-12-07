package org.geysermc.geyser.session.cache;

import lombok.Generated;
import org.geysermc.geyser.level.chunk.GeyserChunk;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.DataPalette;

public class ChunkCache {
   private final boolean cache;
   private final Long2ObjectMap<GeyserChunk> chunks;
   private int minY;
   private int heightY;

   public ChunkCache(GeyserSession session) {
      this.cache = !session.getGeyser().getWorldManager().hasOwnChunkCache();
      this.chunks = this.cache ? new Long2ObjectOpenHashMap<>() : null;
   }

   public void addToCache(int x, int z, DataPalette[] chunks) {
      if (this.cache) {
         long chunkPosition = MathUtils.chunkPositionToLong(x, z);
         GeyserChunk geyserChunk = GeyserChunk.from(chunks);
         this.chunks.put(chunkPosition, geyserChunk);
      }
   }

   private GeyserChunk getChunk(int chunkX, int chunkZ) {
      long chunkPosition = MathUtils.chunkPositionToLong(chunkX, chunkZ);
      return this.chunks.getOrDefault(chunkPosition, null);
   }

   @Deprecated
   public DataPalette getChunkSection(int chunkX, int chunkY, int chunkZ, boolean createIfAbsent) {
      GeyserChunk chunk = this.getChunk(chunkX, chunkZ);
      if (chunk == null) {
         return null;
      } else if (chunkY >= this.getChunkMinY() && chunkY - this.getChunkMinY() <= chunk.sections().length - 1) {
         DataPalette palette = chunk.sections()[chunkY - this.getChunkMinY()];
         if (createIfAbsent && palette == null) {
            palette = DataPalette.createForBlockState(0, BlockRegistries.BLOCK_STATES.get().size());
            chunk.sections()[chunkY - this.getChunkMinY()] = palette;
         }

         return palette;
      } else {
         return null;
      }
   }

   public void updateBlock(int x, int y, int z, int block) {
      if (this.cache) {
         DataPalette palette = this.getChunkSection(x >> 4, y >> 4, z >> 4, true);
         if (palette != null) {
            palette.set(x & 15, y & 15, z & 15, block);
         }
      }
   }

   public int getBlockAt(int x, int y, int z) {
      if (!this.cache) {
         return 0;
      } else {
         DataPalette palette = this.getChunkSection(x >> 4, y >> 4, z >> 4, false);
         return palette == null ? 0 : palette.get(x & 15, y & 15, z & 15);
      }
   }

   public void removeChunk(int chunkX, int chunkZ) {
      if (this.cache) {
         long chunkPosition = MathUtils.chunkPositionToLong(chunkX, chunkZ);
         this.chunks.remove(chunkPosition);
      }
   }

   public void clear() {
      if (this.cache) {
         this.chunks.clear();
      }
   }

   public int getChunkMinY() {
      return this.minY >> 4;
   }

   public int getChunkHeightY() {
      return this.heightY >> 4;
   }

   @Generated
   public boolean isCache() {
      return this.cache;
   }

   @Generated
   public void setMinY(final int minY) {
      this.minY = minY;
   }

   @Generated
   public void setHeightY(final int heightY) {
      this.heightY = heightY;
   }
}
