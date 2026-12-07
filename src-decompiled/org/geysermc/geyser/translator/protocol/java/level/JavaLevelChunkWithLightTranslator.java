package org.geysermc.geyser.translator.protocol.java.level;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.BitSet;
import java.util.List;
import java.util.Map.Entry;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.packet.LevelChunkPacket;
import org.geysermc.geyser.entity.type.ItemFrameEntity;
import org.geysermc.geyser.level.BedrockDimension;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.chunk.BlockStorage;
import org.geysermc.geyser.level.chunk.GeyserChunkSection;
import org.geysermc.geyser.level.chunk.bitarray.BitArray;
import org.geysermc.geyser.level.chunk.bitarray.BitArrayVersion;
import org.geysermc.geyser.level.chunk.bitarray.SingletonBitArray;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntImmutableList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntLists;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.translator.level.BiomeTranslator;
import org.geysermc.geyser.translator.level.block.entity.BedrockChunkWantsBlockEntityTag;
import org.geysermc.geyser.translator.level.block.entity.BlockEntityTranslator;
import org.geysermc.geyser.translator.level.block.entity.SkullBlockEntityTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.BlockEntityUtils;
import org.geysermc.geyser.util.ChunkUtils;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.BitStorage;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.ChunkSection;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.DataPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.GlobalPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.Palette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.SingletonPalette;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityInfo;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelChunkWithLightPacket;

@Translator(
   packet = ClientboundLevelChunkWithLightPacket.class
)
public class JavaLevelChunkWithLightTranslator extends PacketTranslator<ClientboundLevelChunkWithLightPacket> {
   public void translate(GeyserSession session, ClientboundLevelChunkWithLightPacket packet) {
      if (session.isSpawned()) {
         ChunkUtils.updateChunkPosition(session, session.getPlayerEntity().position().toInt());
      }

      int yOffset = session.getChunkCache().getChunkMinY();
      int chunkSize = session.getChunkCache().getChunkHeightY();
      DataPalette[] javaChunks = new DataPalette[chunkSize];
      DataPalette[] javaBiomes = new DataPalette[chunkSize];
      BlockEntityInfo[] blockEntities = packet.getBlockEntities();
      List<NbtMap> bedrockBlockEntities = new ObjectArrayList<>(blockEntities.length);
      BitSet waterloggedPaletteIds = new BitSet();
      BitSet bedrockOnlyBlockEntityIds = new BitSet();
      BedrockDimension bedrockDimension = session.getBedrockDimension();
      int maxBedrockSectionY = (bedrockDimension.height() >> 4) - 1;
      ByteBuf byteBuf = null;
      int sectionCountDiff = yOffset - (bedrockDimension.minY() >> 4);
      GeyserChunkSection[] sections = new GeyserChunkSection[chunkSize + sectionCountDiff];

      label437: {
         try {
            ByteBuf in = Unpooled.wrappedBuffer(packet.getChunkData());

            for (int sectionY = 0; sectionY < chunkSize; sectionY++) {
               ChunkSection javaSection = MinecraftTypes.readChunkSection(
                  in, BlockRegistries.BLOCK_STATES.get().size(), session.getRegistryCache().registry(JavaRegistries.BIOME).size()
               );
               javaChunks[sectionY] = javaSection.getBlockData();
               javaBiomes[sectionY] = javaSection.getBiomeData();
               int bedrockSectionY = sectionY + sectionCountDiff;
               int subChunkIndex = sectionY + yOffset;
               if (bedrockSectionY >= 0 && maxBedrockSectionY >= bedrockSectionY && !javaSection.isBlockCountEmpty()) {
                  Palette javaPalette = javaSection.getBlockData().getPalette();
                  BitStorage javaData = javaSection.getBlockData().getStorage();
                  if (javaPalette instanceof GlobalPalette) {
                     GeyserChunkSection section = new GeyserChunkSection(session.getBlockMappings().getBedrockAir().getRuntimeId(), subChunkIndex);

                     for (int yzx = 0; yzx < 4096; yzx++) {
                        int javaId = javaData.get(yzx);
                        BlockState state = BlockState.of(javaId);
                        int bedrockId = session.getBlockMappings().getBedrockBlockId(javaId);
                        int xzy = ChunkUtils.indexYZXtoXZY(yzx);
                        section.getBlockStorageArray()[0].setFullBlock(xzy, bedrockId);
                        if (BlockRegistries.WATERLOGGED.get().get(javaId)) {
                           section.getBlockStorageArray()[1].setFullBlock(xzy, session.getBlockMappings().getBedrockWater().getRuntimeId());
                        }

                        if (state.block() instanceof BedrockChunkWantsBlockEntityTag blockEntity) {
                           bedrockBlockEntities.add(
                              blockEntity.createTag(
                                 session,
                                 Vector3i.from(
                                    (packet.getX() << 4) + (yzx & 15), (sectionY + yOffset << 4) + (yzx >> 8 & 15), (packet.getZ() << 4) + (yzx >> 4 & 15)
                                 ),
                                 state
                              )
                           );
                        }
                     }

                     sections[bedrockSectionY] = section;
                  } else if (javaPalette instanceof SingletonPalette) {
                     int javaIdx = javaPalette.idToState(0);
                     int bedrockIdx = session.getBlockMappings().getBedrockBlockId(javaIdx);
                     BlockStorage blockStorage = new BlockStorage(SingletonBitArray.INSTANCE, IntLists.singleton(bedrockIdx));
                     if (BlockRegistries.WATERLOGGED.get().get(javaIdx)) {
                        BlockStorage waterlogged = new BlockStorage(
                           SingletonBitArray.INSTANCE, IntLists.singleton(session.getBlockMappings().getBedrockWater().getRuntimeId())
                        );
                        sections[bedrockSectionY] = new GeyserChunkSection(new BlockStorage[]{blockStorage, waterlogged}, subChunkIndex);
                     } else {
                        sections[bedrockSectionY] = new GeyserChunkSection(new BlockStorage[]{blockStorage}, subChunkIndex);
                     }
                  } else {
                     IntList bedrockPalette = new IntArrayList(javaPalette.size());
                     int airPaletteId = -1;
                     waterloggedPaletteIds.clear();
                     bedrockOnlyBlockEntityIds.clear();

                     for (int i = 0; i < javaPalette.size(); i++) {
                        int javaIdx = javaPalette.idToState(i);
                        bedrockPalette.add(session.getBlockMappings().getBedrockBlockId(javaIdx));
                        if (BlockRegistries.WATERLOGGED.get().get(javaIdx)) {
                           waterloggedPaletteIds.set(i);
                        }

                        if (javaIdx == 0) {
                           ;
                        }

                        BlockState statex = BlockState.of(javaIdx);
                        if (statex.block() instanceof BedrockChunkWantsBlockEntityTag) {
                           bedrockOnlyBlockEntityIds.set(i);
                        }
                     }

                     if (!bedrockOnlyBlockEntityIds.isEmpty()) {
                        for (int yzx = 0; yzx < 4096; yzx++) {
                           int paletteId = javaData.get(yzx);
                           if (bedrockOnlyBlockEntityIds.get(paletteId)) {
                              BlockState statex = BlockState.of(javaPalette.idToState(paletteId));
                              bedrockBlockEntities.add(
                                 ((BedrockChunkWantsBlockEntityTag)statex.block())
                                    .createTag(
                                       session,
                                       Vector3i.from(
                                          (packet.getX() << 4) + (yzx & 15),
                                          (sectionY + yOffset << 4) + (yzx >> 8 & 15),
                                          (packet.getZ() << 4) + (yzx >> 4 & 15)
                                       ),
                                       statex
                                    )
                              );
                           }
                        }
                     }

                     int bedrockDataBits = 32 - Integer.numberOfLeadingZeros(javaPalette.size());
                     BitArray bedrockData = BitArrayVersion.forBitsCeil(bedrockDataBits).createArray(4096);
                     BlockStorage layer0 = new BlockStorage(bedrockData, bedrockPalette);
                     BlockStorage[] layers;
                     if (waterloggedPaletteIds.isEmpty()) {
                        for (int yzxx = 0; yzxx < 4096; yzxx++) {
                           int paletteId = javaData.get(yzxx);
                           int xzyx = ChunkUtils.indexYZXtoXZY(yzxx);
                           bedrockData.set(xzyx, paletteId);
                        }

                        layers = new BlockStorage[]{layer0};
                     } else {
                        int[] layer1Data = new int[128];

                        for (int yzxx = 0; yzxx < 4096; yzxx++) {
                           int paletteId = javaData.get(yzxx);
                           int xzyx = ChunkUtils.indexYZXtoXZY(yzxx);
                           bedrockData.set(xzyx, paletteId);
                           if (waterloggedPaletteIds.get(paletteId)) {
                              layer1Data[xzyx >> 5] = layer1Data[xzyx >> 5] | 1 << (xzyx & 31);
                           }
                        }

                        IntList layer1Palette = IntList.of(
                           session.getBlockMappings().getBedrockAir().getRuntimeId(), session.getBlockMappings().getBedrockWater().getRuntimeId()
                        );
                        layers = new BlockStorage[]{layer0, new BlockStorage(BitArrayVersion.V1.createArray(4096, layer1Data), layer1Palette)};
                     }

                     sections[bedrockSectionY] = new GeyserChunkSection(layers, subChunkIndex);
                  }
               }
            }

            if (!session.getErosionHandler().isActive()) {
               session.getChunkCache().addToCache(packet.getX(), packet.getZ(), javaChunks);
            }

            int chunkBlockX = packet.getX() << 4;
            int chunkBlockZ = packet.getZ() << 4;

            for (BlockEntityInfo blockEntity : blockEntities) {
               BlockEntityType type = blockEntity.getType();
               NbtMap tag = blockEntity.getNbt();
               if (type != null) {
                  int x = blockEntity.getX();
                  int y = blockEntity.getY();
                  int z = blockEntity.getZ();
                  DataPalette section = javaChunks[(y >> 4) - yOffset];
                  BlockState blockState = BlockState.of(section.get(x, y & 15, z));
                  BlockEntityTranslator blockEntityTranslator = BlockEntityUtils.getBlockEntityTranslator(type);
                  if (type == blockState.block().blockEntityType()) {
                     bedrockBlockEntities.add(blockEntityTranslator.getBlockEntityTag(session, type, x + chunkBlockX, y, z + chunkBlockZ, tag, blockState));
                     if (session.getPreferencesCache().showCustomSkulls() && type == BlockEntityType.SKULL && tag != null && tag.containsKey("profile")) {
                        BlockDefinition blockDefinition = SkullBlockEntityTranslator.translateSkull(
                           session, tag, Vector3i.from(x + chunkBlockX, y, z + chunkBlockZ), blockState
                        );
                        if (blockDefinition != null) {
                           int bedrockSectionY = (y >> 4) - (bedrockDimension.minY() >> 4);
                           int subChunkIndex = (y >> 4) + (bedrockDimension.minY() >> 4);
                           if (0 <= bedrockSectionY && bedrockSectionY < maxBedrockSectionY) {
                              GeyserChunkSection bedrockSection = sections[bedrockSectionY];
                              IntList palette = bedrockSection.getBlockStorageArray()[0].getPalette();
                              if (palette instanceof IntImmutableList || palette instanceof IntLists.Singleton) {
                                 bedrockSection = bedrockSection.copy(subChunkIndex);
                                 sections[bedrockSectionY] = bedrockSection;
                              }

                              bedrockSection.setFullBlock(x, y & 15, z, 0, blockDefinition.getRuntimeId());
                           }
                        }
                     }
                  }
               }
            }

            int sectionCount = sections.length - 1;

            while (sectionCount >= 0 && sections[sectionCount] == null) {
               sectionCount--;
            }

            sectionCount++;
            int biomeCount = bedrockDimension.height() >> 4;
            int size = 0;

            for (int i = 0; i < sectionCount; i++) {
               GeyserChunkSection section = sections[i];
               if (section != null) {
                  size += section.estimateNetworkSize();
               } else {
                  size += ChunkUtils.EMPTY_CHUNK_SECTION_SIZE;
               }
            }

            size += ChunkUtils.EMPTY_BIOME_DATA.length * biomeCount;
            size = ++size + bedrockBlockEntities.size() * 64;
            byteBuf = Unpooled.buffer(size);

            for (int ix = 0; ix < sectionCount; ix++) {
               GeyserChunkSection section = sections[ix];
               if (section != null) {
                  section.writeToNetwork(byteBuf);
               } else {
                  int subChunkIndex = ix + (bedrockDimension.minY() >> 4);
                  new GeyserChunkSection(ChunkUtils.EMPTY_BLOCK_STORAGE, subChunkIndex).writeToNetwork(byteBuf);
               }
            }

            int dimensionOffset = bedrockDimension.minY() >> 4;

            for (int ixx = 0; ixx < biomeCount; ixx++) {
               int biomeYOffset = dimensionOffset + ixx;
               if (biomeYOffset < yOffset) {
                  byteBuf.writeBytes(ChunkUtils.EMPTY_BIOME_DATA);
               } else if (biomeYOffset >= chunkSize + yOffset) {
                  byteBuf.writeByte(255);
               } else {
                  BiomeTranslator.toNewBedrockBiome(session, javaBiomes[ixx + (dimensionOffset - yOffset)]).writeToNetwork(byteBuf);
               }
            }

            byteBuf.writeByte(0);
            NBTOutputStream nbtStream = NbtUtils.createNetworkWriter(new ByteBufOutputStream(byteBuf));

            for (NbtMap blockEntityx : bedrockBlockEntities) {
               nbtStream.writeTag(blockEntityx);
            }

            LevelChunkPacket levelChunkPacket = new LevelChunkPacket();
            levelChunkPacket.setSubChunksLength(sectionCount);
            levelChunkPacket.setCachingEnabled(false);
            levelChunkPacket.setChunkX(packet.getX());
            levelChunkPacket.setChunkZ(packet.getZ());
            levelChunkPacket.setData(byteBuf.retainedSlice());
            levelChunkPacket.setDimension(session.getBedrockDimension().bedrockId());
            session.sendUpstreamPacket(levelChunkPacket);
            break label437;
         } catch (IOException var40) {
            session.getGeyser().getLogger().error("IO error while encoding chunk", var40);
         } finally {
            if (byteBuf != null) {
               byteBuf.release();
            }
         }

         return;
      }

      for (Entry<Vector3i, ItemFrameEntity> entry : session.getItemFrameCache().entrySet()) {
         Vector3i position = entry.getKey();
         if (position.getX() >> 4 == packet.getX() && position.getZ() >> 4 == packet.getZ()) {
            entry.getValue().updateBlock(true);
         }
      }
   }
}
