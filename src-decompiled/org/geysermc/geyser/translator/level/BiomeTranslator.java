package org.geysermc.geyser.translator.level;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.level.JavaDimension;
import org.geysermc.geyser.level.chunk.BlockStorage;
import org.geysermc.geyser.level.chunk.bitarray.BitArray;
import org.geysermc.geyser.level.chunk.bitarray.BitArrayVersion;
import org.geysermc.geyser.level.chunk.bitarray.SingletonBitArray;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntLists;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistry;
import org.geysermc.geyser.session.cache.registry.RegistryEntryContext;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.BitStorage;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.DataPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.GlobalPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.Palette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.SingletonPalette;

public class BiomeTranslator {
   private static final int UNKNOWN_BIOME = -1;

   public static int loadServerBiome(RegistryEntryContext entry) {
      String javaIdentifier = entry.id().asString();
      return ((Object2IntMap)Registries.BIOME_IDENTIFIERS.get()).getOrDefault(javaIdentifier, -1);
   }

   private static int bedrockBiomeId(GeyserSession session, JavaRegistry<Integer> biomeTranslations, int javaId) {
      Integer bedrockId = javaId < 0 ? null : biomeTranslations.byId(javaId);
      return bedrockId != null && bedrockId != -1 ? bedrockId : fallbackBiomeId(session.getDimensionType());
   }

   private static int fallbackBiomeId(@Nullable JavaDimension dimension) {
      String identifier;
      if (dimension == null) {
         identifier = "minecraft:ocean";
      } else if (dimension.isNetherLike()) {
         identifier = "minecraft:nether_wastes";
      } else if (dimension.bedrockId() == 2) {
         identifier = "minecraft:the_end";
      } else {
         identifier = "minecraft:ocean";
      }

      return ((Object2IntMap)Registries.BIOME_IDENTIFIERS.get()).getOrDefault(identifier, 0);
   }

   public static BlockStorage toNewBedrockBiome(GeyserSession session, DataPalette biomeData) {
      JavaRegistry<Integer> biomeTranslations = session.getRegistryCache().registry(JavaRegistries.BIOME);
      Palette palette = biomeData.getPalette();
      if (palette instanceof SingletonPalette) {
         int biomeId = bedrockBiomeId(session, biomeTranslations, palette.idToState(0));
         return new BlockStorage(SingletonBitArray.INSTANCE, IntLists.singleton(biomeId));
      } else {
         BlockStorage storage;
         if (!(palette instanceof GlobalPalette)) {
            BitStorage bitStorage = biomeData.getStorage();
            int size = palette.size();
            int firstIdx = bitStorage.get(0);
            boolean allSame = true;

            for (int i = 1; i < 64; i++) {
               if (bitStorage.get(i) != firstIdx) {
                  allSame = false;
                  break;
               }
            }

            if (allSame) {
               int biomeId = bedrockBiomeId(session, biomeTranslations, palette.idToState(firstIdx));
               storage = new BlockStorage(SingletonBitArray.INSTANCE, IntLists.singleton(biomeId));
            } else {
               BitArray bitArray = BitArrayVersion.forBitsCeil(bitStorage.getBitsPerEntry()).createArray(4096);
               IntList bedrockPalette = new IntArrayList(size);

               for (int ix = 0; ix < size; ix++) {
                  int javaId = palette.idToState(ix);
                  bedrockPalette.add(bedrockBiomeId(session, biomeTranslations, javaId));
               }

               for (int ix = 0; ix < 64; ix++) {
                  int idx = bitStorage.get(ix);
                  int x = ix & 3;
                  int y = ix >> 4 & 3;
                  int z = ix >> 2 & 3;
                  multiplyIdToStorage(bitArray, idx, x, y, z);
               }

               storage = new BlockStorage(bitArray, bedrockPalette);
            }
         } else {
            storage = new BlockStorage(0);

            for (int ix = 0; ix < 64; ix++) {
               int javaId = palette.idToState(biomeData.getStorage().get(ix));
               int x = ix & 3;
               int y = ix >> 4 & 3;
               int z = ix >> 2 & 3;
               int biomeId = bedrockBiomeId(session, biomeTranslations, javaId);
               int idx = storage.idFor(biomeId);
               multiplyIdToStorage(storage.getBitArray(), idx, x, y, z);
            }
         }

         return storage;
      }
   }

   private static void multiplyIdToStorage(final BitArray bitArray, final int idx, final int x, final int y, final int z) {
      for (int blockX = x << 2; blockX < (x << 2) + 4; blockX++) {
         for (int blockZ = z << 2; blockZ < (z << 2) + 4; blockZ++) {
            for (int blockY = y << 2; blockY < (y << 2) + 4; blockY++) {
               bitArray.set(blockX << 8 | blockZ << 4 | blockY, idx);
            }
         }
      }
   }
}
