package org.geysermc.geyser.registry.populator;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import lombok.Generated;
import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.nbt.NbtUtils;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.codec.v2193.Bedrock_v2193;
import org.cloudburstmc.protocol.bedrock.codec.v786.Bedrock_v786;
import org.cloudburstmc.protocol.bedrock.codec.v800.Bedrock_v800;
import org.cloudburstmc.protocol.bedrock.codec.v818.Bedrock_v818;
import org.cloudburstmc.protocol.bedrock.codec.v819.Bedrock_v819;
import org.cloudburstmc.protocol.bedrock.codec.v827.Bedrock_v827;
import org.cloudburstmc.protocol.bedrock.codec.v844.Bedrock_v844;
import org.cloudburstmc.protocol.bedrock.codec.v859.Bedrock_v859;
import org.cloudburstmc.protocol.bedrock.codec.v860.Bedrock_v860;
import org.cloudburstmc.protocol.bedrock.codec.v898.Bedrock_v898;
import org.cloudburstmc.protocol.bedrock.codec.v924.Bedrock_v924;
import org.cloudburstmc.protocol.bedrock.codec.v944.Bedrock_v944;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.cloudburstmc.protocol.bedrock.data.BlockPropertyData;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.CustomBlockState;
import org.geysermc.geyser.api.block.custom.nonvanilla.JavaBlockState;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.FlowerPotBlock;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectIntPair;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.populator.conversion.BlockDowngrader;
import org.geysermc.geyser.registry.type.BlockMappings;
import org.geysermc.geyser.registry.type.GeyserBedrockBlock;
import org.geysermc.geyser.util.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BlockRegistryPopulator {
   @Generated
   private static final Logger log = LoggerFactory.getLogger(BlockRegistryPopulator.class);
   private static List<NbtMap> BLOCKS_NBT;
   public static int MIN_CUSTOM_RUNTIME_ID = -1;
   public static int JAVA_BLOCKS_SIZE = -1;
   private static final long FNV1_64_OFFSET_BASIS = -3750763034362895579L;
   private static final long FNV1_64_PRIME = 1099511628211L;

   private static BlockRegistryPopulator.Remapper downgrader(int protocolVersion) {
      UnaryOperator<NbtMap> converter = BlockDowngrader.forProtocol(protocolVersion);
      return converter::apply;
   }

   public static void populate(BlockRegistryPopulator.Stage stage) {
      switch (stage) {
         case PRE_INIT:
         case POST_INIT:
            nullifyBlocksNbt();
            break;
         case INIT_JAVA:
            registerJavaBlocks();
            break;
         case INIT_BEDROCK:
            registerBedrockBlocks();
            break;
         default:
            throw new IllegalArgumentException("Unknown stage: " + stage);
      }
   }

   private static void nullifyBlocksNbt() {
      BLOCKS_NBT = null;
   }

   private static void registerBedrockBlocks() {
      ImmutableMap<ObjectIntPair<String>, BlockRegistryPopulator.Remapper> blockMappers = ImmutableMap.builder()
         .put(ObjectIntPair.of("1_21_70", Bedrock_v786.CODEC.getProtocolVersion()), downgrader(Bedrock_v786.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("1_21_80", Bedrock_v800.CODEC.getProtocolVersion()), downgrader(Bedrock_v800.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("1_21_90", Bedrock_v818.CODEC.getProtocolVersion()), downgrader(Bedrock_v818.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("1_21_90", Bedrock_v819.CODEC.getProtocolVersion()), downgrader(Bedrock_v819.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("1_21_100", Bedrock_v827.CODEC.getProtocolVersion()), downgrader(Bedrock_v827.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("1_21_110", Bedrock_v844.CODEC.getProtocolVersion()), downgrader(Bedrock_v844.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("1_21_110", Bedrock_v859.CODEC.getProtocolVersion()), downgrader(Bedrock_v859.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("1_21_110", Bedrock_v860.CODEC.getProtocolVersion()), downgrader(Bedrock_v860.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("1_21_110", Bedrock_v898.CODEC.getProtocolVersion()), downgrader(Bedrock_v898.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("26_0", Bedrock_v924.CODEC.getProtocolVersion()), downgrader(Bedrock_v924.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("26_10", Bedrock_v944.CODEC.getProtocolVersion()), downgrader(Bedrock_v944.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("26_20", Bedrock_v975.CODEC.getProtocolVersion()), downgrader(Bedrock_v975.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("26_30", Bedrock_v1001.CODEC.getProtocolVersion()), downgrader(Bedrock_v1001.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("26_40", Bedrock_v2168.CODEC.getProtocolVersion()), downgrader(Bedrock_v2168.CODEC.getProtocolVersion()))
         .put(ObjectIntPair.of("26_50", Bedrock_v2193.CODEC.getProtocolVersion()), (BlockRegistryPopulator.Remapper)tag -> tag)
         .build();
      Interner<NbtMap> statesInterner = Interners.newStrongInterner();
      UnmodifiableIterator var2 = blockMappers.keySet().iterator();

      while (var2.hasNext()) {
         ObjectIntPair<String> palette = (ObjectIntPair<String>)var2.next();
         int protocolVersion = palette.valueInt();

         List<NbtMap> vanillaBlockStates;
         List<NbtMap> blockStates;
         try (
            InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow(String.format("bedrock/block_palette.%s.nbt", palette.key()));
            NBTInputStream nbtInputStream = new NBTInputStream(new DataInputStream(new GZIPInputStream(stream)), true, true);
         ) {
            NbtMap blockPalette = (NbtMap)nbtInputStream.readTag();
            vanillaBlockStates = new ArrayList<>(blockPalette.getList("blocks", NbtType.COMPOUND));

            for (int i = 0; i < vanillaBlockStates.size(); i++) {
               NbtMapBuilder builder = vanillaBlockStates.get(i).toBuilder();
               builder.remove("version");
               builder.remove("name_hash");
               builder.remove("network_id");
               builder.remove("block_id");
               builder.putCompound("states", (NbtMap)statesInterner.intern((NbtMap)builder.remove("states")));
               vanillaBlockStates.set(i, builder.build());
            }

            blockStates = new ArrayList<>(vanillaBlockStates);
         } catch (Exception var61) {
            throw new AssertionError("Unable to get blocks from runtime block states", var61);
         }

         List<BlockPropertyData> customBlockProperties = new ArrayList<>();
         List<NbtMap> customBlockStates = new ArrayList<>();
         List<CustomBlockState> customExtBlockStates = new ArrayList<>();
         int[] remappedVanillaIds = new int[0];
         InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrNull(String.format("bedrock/data_driven_blocks.%s.nbt", palette.key()));
         if (stream != null) {
            try {
               InputStream customBlocksSupported = stream;

               try (NBTInputStream nbtInputStream = new NBTInputStream(new DataInputStream(new GZIPInputStream(stream)))) {
                  NbtMap dataDrivenBlocks = (NbtMap)nbtInputStream.readTag();

                  for (Entry<String, Object> entry : dataDrivenBlocks.entrySet()) {
                     customBlockProperties.add(new BlockPropertyData(entry.getKey(), (NbtMap)entry.getValue()));
                  }
               } catch (Throwable var57) {
                  if (stream != null) {
                     try {
                        customBlocksSupported.close();
                     } catch (Throwable var52) {
                        var57.addSuppressed(var52);
                     }
                  }

                  throw var57;
               }

               if (stream != null) {
                  stream.close();
               }
            } catch (IOException var58) {
               throw new AssertionError("Unable to get data driven blocks from runtime definitions", var58);
            }
         }

         boolean customBlocksSupported = GameProtocol.is26_30orHigher(protocolVersion);
         if (BlockRegistries.CUSTOM_BLOCKS.get().length != 0 && customBlocksSupported) {
            CustomBlockRegistryPopulator.BLOCK_ID.set(10000);

            for (CustomBlockData customBlock : BlockRegistries.CUSTOM_BLOCKS.get()) {
               customBlockProperties.add(CustomBlockRegistryPopulator.generateBlockPropertyData(customBlock));
               CustomBlockRegistryPopulator.generateCustomBlockStates(customBlock, customBlockStates, customExtBlockStates);
            }

            blockStates.addAll(customBlockStates);
            GeyserImpl.getInstance().getLogger().debug("Added " + customBlockStates.size() + " custom block states to v" + protocolVersion + " palette.");
            blockStates.sort((a, b) -> Long.compareUnsigned(fnv164(a.getString("name")), fnv164(b.getString("name"))));
         }

         Object2ObjectMap<NbtMap, GeyserBedrockBlock> blockStateOrderedMap = new Object2ObjectOpenHashMap<>(blockStates.size());
         GeyserBedrockBlock[] bedrockRuntimeMap = new GeyserBedrockBlock[blockStates.size()];

         for (int i = 0; i < blockStates.size(); i++) {
            NbtMap tag = blockStates.get(i);
            GeyserBedrockBlock block = new GeyserBedrockBlock(i, tag);
            if (blockStateOrderedMap.put(tag, block) != null) {
               throw new AssertionError("Duplicate block states in Bedrock palette: " + tag);
            }

            bedrockRuntimeMap[i] = block;
         }

         Object2ObjectMap<CustomBlockState, GeyserBedrockBlock> customBlockStateDefinitions = Object2ObjectMaps.emptyMap();
         if (BlockRegistries.CUSTOM_BLOCKS.get().length != 0 && customBlocksSupported) {
            customBlockStateDefinitions = new Object2ObjectOpenHashMap<>(customExtBlockStates.size());

            for (int i = 0; i < customExtBlockStates.size(); i++) {
               NbtMap tag = customBlockStates.get(i);
               CustomBlockState blockState = customExtBlockStates.get(i);
               GeyserBedrockBlock bedrockBlock = blockStateOrderedMap.get(tag);
               customBlockStateDefinitions.put(blockState, bedrockBlock);
            }

            remappedVanillaIds = new int[vanillaBlockStates.size()];

            for (int i = 0; i < vanillaBlockStates.size(); i++) {
               GeyserBedrockBlock bedrockBlock = blockStateOrderedMap.get(vanillaBlockStates.get(i));
               remappedVanillaIds[i] = bedrockBlock != null ? bedrockBlock.getRuntimeId() : -1;
            }
         }

         int javaRuntimeId = -1;
         List<BlockState> javaBlockStates = BlockRegistries.BLOCK_STATES.get();
         GeyserBedrockBlock airDefinition = null;
         BlockDefinition commandBlockDefinition = null;
         BlockDefinition mobSpawnerBlockDefinition = null;
         BlockDefinition netherPortalBlockDefinition = null;
         BlockDefinition waterDefinition = null;
         BlockDefinition movingBlockDefinition = null;
         Iterator<NbtMap> blocksIterator = BLOCKS_NBT.iterator();
         BlockRegistryPopulator.Remapper stateMapper = (BlockRegistryPopulator.Remapper)blockMappers.get(palette);
         GeyserBedrockBlock[] javaToBedrockBlocks = new GeyserBedrockBlock[JAVA_BLOCKS_SIZE];
         GeyserBedrockBlock[] javaToVanillaBedrockBlocks = new GeyserBedrockBlock[JAVA_BLOCKS_SIZE];
         Int2ObjectOpenHashMap<String> javaToBedrockIdentifiers = new Int2ObjectOpenHashMap<>();
         Block lastBlockSeen = null;
         List<Block> javaPottable = BlockRegistries.JAVA_BLOCKS.get().parallelStream().flatMap(block -> {
            if (block instanceof FlowerPotBlock flowerPot && flowerPot.flower() != Blocks.AIR) {
               return Stream.of(flowerPot.flower());
            }

            return null;
         }).toList();
         Map<Block, NbtMap> flowerPotBlocks = new Object2ObjectOpenHashMap<>();
         Map<NbtMap, BlockDefinition> itemFrames = new Object2ObjectOpenHashMap<>();
         IntArrayList collisionIgnoredBlocks = new IntArrayList();
         Set<BlockDefinition> jigsawDefinitions = new ObjectOpenHashSet<>();
         Map<String, BlockDefinition> structureBlockDefinitions = new Object2ObjectOpenHashMap<>();
         BlockMappings.BlockMappingsBuilder builder = BlockMappings.builder();
         Map<String, GeyserBedrockBlock> firstDefinitionByName = null;
         int unsupportedBlocks = 0;
         List<String> unsupportedBlockSamples = new ArrayList<>();

         while (blocksIterator.hasNext()) {
            javaRuntimeId++;
            NbtMap entry = blocksIterator.next();
            BlockState blockState = javaBlockStates.get(javaRuntimeId);
            String javaId = blockState.toString();
            NbtMap originalBedrockTag = buildBedrockState(blockState, entry);
            NbtMap bedrockTag = stateMapper.remap(originalBedrockTag);
            GeyserBedrockBlock vanillaBedrockDefinition = blockStateOrderedMap.get(bedrockTag);
            CustomBlockState blockStateOverride = customBlocksSupported
               ? BlockRegistries.CUSTOM_BLOCK_STATE_OVERRIDES.get(Integer.valueOf(javaRuntimeId))
               : null;
            GeyserBedrockBlock bedrockDefinition;
            if (blockStateOverride == null) {
               bedrockDefinition = vanillaBedrockDefinition;
               if (vanillaBedrockDefinition == null) {
                  if (firstDefinitionByName == null) {
                     firstDefinitionByName = new Object2ObjectOpenHashMap<>();

                     for (GeyserBedrockBlock definition : bedrockRuntimeMap) {
                        firstDefinitionByName.putIfAbsent(definition.getState().getString("name"), definition);
                     }
                  }

                  bedrockDefinition = firstDefinitionByName.get(bedrockTag.getString("name"));
                  if (bedrockDefinition == null) {
                     bedrockDefinition = firstDefinitionByName.get("minecraft:stone");
                  }

                  if (bedrockDefinition == null) {
                     throw new RuntimeException(
                        "Unable to find %s Bedrock runtime ID for %s! Original block tag:\n%s\nUpdated block tag:\n%s"
                           .formatted(javaId, palette.key(), originalBedrockTag, bedrockTag)
                     );
                  }

                  vanillaBedrockDefinition = bedrockDefinition;
                  unsupportedBlocks++;
                  if (unsupportedBlockSamples.size() < 5) {
                     unsupportedBlockSamples.add(javaId);
                  }
               }
            } else {
               bedrockDefinition = customBlockStateDefinitions.get(blockStateOverride);
               if (bedrockDefinition == null) {
                  throw new RuntimeException("Unable to find " + javaId + " Bedrock runtime ID! Custom block override: \n" + blockStateOverride);
               }
            }

            switch (javaId) {
               case "minecraft:air":
                  airDefinition = bedrockDefinition;
                  break;
               case "minecraft:water[level=0]":
                  waterDefinition = bedrockDefinition;
                  break;
               case "minecraft:command_block[conditional=false,facing=north]":
                  commandBlockDefinition = bedrockDefinition;
                  break;
               case "minecraft:spawner":
                  mobSpawnerBlockDefinition = bedrockDefinition;
                  break;
               case "minecraft:moving_piston[facing=north,type=normal]":
                  movingBlockDefinition = bedrockDefinition;
            }

            Block block = blockState.block();
            if (block != lastBlockSeen) {
               lastBlockSeen = block;
               String bedrockName = bedrockDefinition.getState().getString("name");
               if (!block.javaIdentifier().toString().equals(bedrockName)) {
                  javaToBedrockIdentifiers.put(block.javaId(), bedrockName.substring("minecraft:".length()).intern());
               }
            }

            if (block == Blocks.JIGSAW) {
               jigsawDefinitions.add(bedrockDefinition);
            }

            if (block == Blocks.STRUCTURE_BLOCK) {
               String mode = blockState.getValue(Properties.STRUCTUREBLOCK_MODE);
               structureBlockDefinitions.put(mode.toUpperCase(Locale.ROOT), bedrockDefinition);
            }

            if (block == Blocks.NETHER_PORTAL) {
               netherPortalBlockDefinition = bedrockDefinition;
            }

            if (block == Blocks.BAMBOO || block == Blocks.POINTED_DRIPSTONE) {
               collisionIgnoredBlocks.add(javaRuntimeId);
            }

            boolean waterlogged = blockState.getValue(Properties.WATERLOGGED, false)
               || block == Blocks.BUBBLE_COLUMN
               || block == Blocks.KELP
               || block == Blocks.KELP_PLANT
               || block == Blocks.SEAGRASS
               || block == Blocks.TALL_SEAGRASS;
            if (waterlogged) {
               BlockRegistries.WATERLOGGED.get().set(javaRuntimeId);
            }

            if (javaPottable.contains(block)) {
               flowerPotBlocks.put(block, blockStates.get(bedrockDefinition.getRuntimeId()));
            }

            javaToVanillaBedrockBlocks[javaRuntimeId] = vanillaBedrockDefinition;
            javaToBedrockBlocks[javaRuntimeId] = bedrockDefinition;
         }

         if (unsupportedBlocks > 0) {
            GeyserImpl.getInstance()
               .getLogger()
               .debug(
                  "Для палитры "
                     + palette.key()
                     + " (v"
                     + protocolVersion
                     + ") "
                     + unsupportedBlocks
                     + " состояний блоков заменены на запасные, например: "
                     + unsupportedBlockSamples
               );
         }

         builder.collisionIgnoredBlocks(collisionIgnoredBlocks);
         if (commandBlockDefinition == null) {
            throw new AssertionError("Unable to find command block in palette");
         }

         builder.commandBlock(commandBlockDefinition);
         if (mobSpawnerBlockDefinition == null) {
            throw new AssertionError("Unable to find mob spawner block in palette");
         }

         builder.mobSpawnerBlock(mobSpawnerBlockDefinition);
         if (netherPortalBlockDefinition == null) {
            throw new AssertionError("Unable to find nether portal block in palette");
         }

         builder.netherPortalBlock(netherPortalBlockDefinition);
         if (waterDefinition == null) {
            throw new AssertionError("Unable to find water in palette");
         }

         builder.bedrockWater(waterDefinition);
         if (airDefinition == null) {
            throw new AssertionError("Unable to find air in palette");
         }

         builder.bedrockAir(airDefinition);
         if (movingBlockDefinition == null) {
            throw new AssertionError("Unable to find moving block in palette");
         }

         builder.bedrockMovingBlock(movingBlockDefinition);
         Map<JavaBlockState, CustomBlockState> nonVanillaStateOverrides = BlockRegistries.NON_VANILLA_BLOCK_STATE_OVERRIDES.get();
         if (!nonVanillaStateOverrides.isEmpty()) {
            Arrays.fill(javaToVanillaBedrockBlocks, MIN_CUSTOM_RUNTIME_ID, javaToVanillaBedrockBlocks.length, airDefinition);
            Arrays.fill(javaToBedrockBlocks, MIN_CUSTOM_RUNTIME_ID, javaToBedrockBlocks.length, airDefinition);

            for (Entry<JavaBlockState, CustomBlockState> entryx : nonVanillaStateOverrides.entrySet()) {
               GeyserBedrockBlock bedrockDefinitionx = customBlockStateDefinitions.get(entryx.getValue());
               if (bedrockDefinitionx == null) {
                  if (customBlocksSupported) {
                     GeyserImpl.getInstance().getLogger().warning("Unable to find custom block for " + entryx.getValue());
                  }
               } else {
                  JavaBlockState javaState = entryx.getKey();
                  int stateRuntimeId = javaState.javaId();
                  boolean waterloggedx = javaState.waterlogged();
                  if (waterloggedx) {
                     BlockRegistries.WATERLOGGED.register(set -> set.set(stateRuntimeId));
                  }

                  javaToVanillaBedrockBlocks[stateRuntimeId] = bedrockDefinitionx;
                  javaToBedrockBlocks[stateRuntimeId] = bedrockDefinitionx;
                  javaToBedrockIdentifiers.put(entryx.getKey().stateGroupId(), entryx.getValue().block().identifier());
               }
            }
         }

         javaToBedrockIdentifiers.trim();
         Object2ObjectMaps.fastForEach(blockStateOrderedMap, entryxx -> {
            String name = ((NbtMap)entryxx.getKey()).getString("name");
            if (name.equals("minecraft:frame") || name.equals("minecraft:glow_frame")) {
               itemFrames.put((NbtMap)entryxx.getKey(), (BlockDefinition)entryxx.getValue());
            }
         });
         BlockRegistries.BLOCKS
            .register(
               Integer.valueOf(palette.valueInt()),
               builder.bedrockRuntimeMap(bedrockRuntimeMap)
                  .javaToBedrockBlocks(javaToBedrockBlocks)
                  .javaToVanillaBedrockBlocks(javaToVanillaBedrockBlocks)
                  .javaToBedrockIdentifiers(javaToBedrockIdentifiers)
                  .stateDefinitionMap(blockStateOrderedMap)
                  .itemFrames(itemFrames)
                  .flowerPotBlocks(flowerPotBlocks)
                  .jigsawStates(jigsawDefinitions)
                  .structureBlockStates(structureBlockDefinitions)
                  .remappedVanillaIds(remappedVanillaIds)
                  .blockProperties(customBlockProperties)
                  .customBlockStateDefinitions(customBlockStateDefinitions)
                  .build()
            );
      }
   }

   private static void registerJavaBlocks() {
      List<NbtMap> blocksNbt;
      try (InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow("mappings/blocks.nbt")) {
         blocksNbt = ((NbtMap)NbtUtils.createGZIPReader(stream).readTag()).getList("bedrock_mappings", NbtType.COMPOUND);
      } catch (Exception var11) {
         throw new AssertionError("Unable to load Java block mappings", var11);
      }

      int javaRuntimeId = -1;

      for (BlockState javaBlockState : BlockRegistries.BLOCK_STATES.get()) {
         javaRuntimeId++;
         String javaId = javaBlockState.toString().intern();
         BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID.register(javaId, Integer.valueOf(javaRuntimeId));
      }

      BLOCKS_NBT = blocksNbt;
      JAVA_BLOCKS_SIZE = blocksNbt.size();

      JsonObject blockInteractionsJson;
      try (InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow("mappings/interactions.json")) {
         blockInteractionsJson = JsonUtils.fromJson(stream);
      } catch (Exception var10) {
         throw new AssertionError("Unable to load Java block interaction mappings", var10);
      }

      BlockRegistries.INTERACTIVE.set(toBlockStateSet(blockInteractionsJson.getAsJsonArray("always_consumes")));
      BlockRegistries.INTERACTIVE_MAY_BUILD.set(toBlockStateSet(blockInteractionsJson.getAsJsonArray("requires_may_build")));
   }

   private static BitSet toBlockStateSet(JsonArray node) {
      BitSet blockStateSet = new BitSet(node.size());

      for (JsonElement javaIdentifier : node) {
         blockStateSet.set(BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID.get().getInt(javaIdentifier.getAsString()));
      }

      return blockStateSet;
   }

   private static NbtMap buildBedrockState(BlockState state, NbtMap nbt) {
      NbtMapBuilder tagBuilder = NbtMap.builder();
      String bedrockIdentifier = "minecraft:" + nbt.getString("bedrock_identifier", state.block().javaIdentifier().value());
      tagBuilder.putString("name", bedrockIdentifier);
      tagBuilder.put("states", nbt.getCompound("state"));
      return tagBuilder.build();
   }

   private static long fnv164(String str) {
      long hash = -3750763034362895579L;

      for (byte b : str.getBytes(StandardCharsets.UTF_8)) {
         hash *= 1099511628211L;
         hash ^= (long)b;
      }

      return hash;
   }

   @FunctionalInterface
   interface Remapper {
      NbtMap remap(NbtMap tag);
   }

   public static enum Stage {
      PRE_INIT,
      INIT_JAVA,
      INIT_BEDROCK,
      POST_INIT;
   }
}
