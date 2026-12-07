package org.geysermc.geyser.registry.populator;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.google.common.collect.SortedSetMultimap;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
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
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemCategory;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemGroup;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemVersion;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.CustomBlockState;
import org.geysermc.geyser.api.block.custom.NonVanillaCustomBlockData;
import org.geysermc.geyser.api.item.custom.v2.CustomItemBedrockOptions;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.NonVanillaCustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.component.geyser.GeyserBlockPlacer;
import org.geysermc.geyser.api.item.custom.v2.component.geyser.GeyserItemDataComponents;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.inventory.item.StoredItemMappings;
import org.geysermc.geyser.item.GeyserCustomMappingData;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.item.custom.GeyserCustomItemDefinition;
import org.geysermc.geyser.item.custom.impl.predicates.GeyserRangeDispatchPredicate;
import org.geysermc.geyser.item.exception.InvalidItemComponentsException;
import org.geysermc.geyser.item.type.BlockItem;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.populator.conversion.Conversion844_827;
import org.geysermc.geyser.registry.populator.conversion.ItemFallbacks;
import org.geysermc.geyser.registry.type.BlockMappings;
import org.geysermc.geyser.registry.type.CustomSkull;
import org.geysermc.geyser.registry.type.GeyserBedrockBlock;
import org.geysermc.geyser.registry.type.GeyserMappingItem;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.registry.type.NonVanillaItemRegistration;
import org.geysermc.geyser.registry.type.PaletteItem;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.geyser.util.JsonUtils;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class ItemRegistryPopulator {
   public static void populate() {
      List<ItemRegistryPopulator.PaletteVersion> paletteVersions = new ArrayList<>(18);
      ItemRegistryPopulator.Remapper pre1_21_110 = Conversion844_827::remapItem;
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_70", Bedrock_v786.CODEC.getProtocolVersion(), pre1_21_110));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_80", Bedrock_v800.CODEC.getProtocolVersion(), pre1_21_110));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_90", Bedrock_v818.CODEC.getProtocolVersion(), pre1_21_110));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_93", Bedrock_v819.CODEC.getProtocolVersion(), pre1_21_110));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_100", Bedrock_v827.CODEC.getProtocolVersion(), pre1_21_110));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_110", Bedrock_v844.CODEC.getProtocolVersion()));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_120", Bedrock_v859.CODEC.getProtocolVersion()));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_120", Bedrock_v860.CODEC.getProtocolVersion()));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("1_21_130", Bedrock_v898.CODEC.getProtocolVersion()));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("26_0", Bedrock_v924.CODEC.getProtocolVersion()));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("26_10", Bedrock_v944.CODEC.getProtocolVersion()));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("26_20", Bedrock_v975.CODEC.getProtocolVersion(), "26_10"));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("26_30", Bedrock_v1001.CODEC.getProtocolVersion()));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("26_40", Bedrock_v2168.CODEC.getProtocolVersion()));
      paletteVersions.add(new ItemRegistryPopulator.PaletteVersion("26_50", Bedrock_v2193.CODEC.getProtocolVersion()));
      GeyserBootstrap bootstrap = GeyserImpl.getInstance().getBootstrap();
      Type mappingItemsType = (new TypeToken<Map<String, GeyserMappingItem>>() {
      }).getType();

      Map<String, GeyserMappingItem> items;
      try (InputStream stream = bootstrap.getResourceOrThrow("mappings/items.json")) {
         items = JsonUtils.fromJson(stream, mappingItemsType);
      } catch (Exception var72) {
         throw new AssertionError("Unable to load Java runtime item IDs", var72);
      }

      Multimap<Identifier, CustomItemDefinition> customItems = MultimapBuilder.hashKeys().arrayListValues().build();
      Multimap<Identifier, NonVanillaCustomItemDefinition> nonVanillaCustomItems = MultimapBuilder.hashKeys().arrayListValues().build();
      CustomItemRegistryPopulator.populate(items, customItems, nonVanillaCustomItems);
      boolean firstMappingsPass = true;

      for (ItemRegistryPopulator.PaletteVersion palette : paletteVersions) {
         Type paletteEntriesType = (new TypeToken<List<PaletteItem>>() {
         }).getType();

         List<PaletteItem> itemEntries;
         try (InputStream stream = bootstrap.getResourceOrThrow(String.format("bedrock/runtime_item_states.%s.json", palette.version()))) {
            itemEntries = JsonUtils.fromJson(stream, paletteEntriesType);
         } catch (Exception var71) {
            throw new AssertionError("Unable to load Bedrock runtime item IDs", var71);
         }

         NbtMap vanillaComponents;
         try (InputStream stream = bootstrap.getResourceOrThrow("bedrock/item_components.%s.nbt".formatted(palette.version()))) {
            vanillaComponents = (NbtMap)NbtUtils.createGZIPReader(stream, true, true).readTag();
         } catch (Exception var70) {
            throw new AssertionError("Unable to load Bedrock item components", var70);
         }

         List<ItemDefinition> componentItemData = new ObjectArrayList<>();
         int nextFreeBedrockId = 0;
         Int2ObjectMap<ItemDefinition> registry = new Int2ObjectOpenHashMap<>();
         Map<String, ItemDefinition> definitions = new Object2ObjectLinkedOpenHashMap<>();

         for (PaletteItem entry : itemEntries) {
            int id = entry.getId();
            if (id >= nextFreeBedrockId) {
               nextFreeBedrockId = id + 1;
            }

            NbtMap components = vanillaComponents.getCompound(entry.getName());
            if (components == null && entry.isComponentBased()) {
               if (!entry.getName().contains("lava_chicken")) {
                  throw new RuntimeException("Could not find vanilla components for vanilla component based item! " + entry.getName());
               }

               components = NbtMap.EMPTY;
            }

            ItemDefinition definition = new SimpleItemDefinition(
               entry.getName().intern(), id, ItemVersion.from(entry.getVersion()), entry.isComponentBased(), components
            );
            if (definition.getIdentifier().equals("minecraft:cake")) {
               definition = new SimpleItemDefinition(
                  entry.getName().intern(), id, ItemVersion.from(entry.getVersion()), true, fromItemDefinitionToDataDriven(definition, 1, null, null, false)
               );
            } else if (definition.getIdentifier().equals("minecraft:armor_stand")) {
               definition = new SimpleItemDefinition(
                  entry.getName().intern(),
                  id,
                  ItemVersion.DATA_DRIVEN,
                  true,
                  fromItemDefinitionToDataDriven(definition, 16, "armor_stand", "item.armor_stand.name", false)
               );
            } else if (definition.getIdentifier().equals("minecraft:firework_rocket")) {
               definition = new SimpleItemDefinition(
                  entry.getName().intern(),
                  id,
                  ItemVersion.DATA_DRIVEN,
                  true,
                  fromItemDefinitionToDataDriven(definition, 64, "fireworks", "item.fireworks.name", true)
               );
            }

            definitions.put(entry.getName(), definition);
            registry.put(definition.getRuntimeId(), definition);
         }

         Object2ObjectMap<String, BlockDefinition> bedrockBlockIdOverrides = new Object2ObjectOpenHashMap<>();
         Object2IntMap<String> blacklistedIdentifiers = new Object2IntOpenHashMap<>();
         Object2ObjectMap<CustomBlockData, ItemDefinition> customBlockItemDefinitions = new Object2ObjectOpenHashMap<>();
         List<ItemDefinition> buckets = new ObjectArrayList<>();
         List<ItemMapping> mappings = new ObjectArrayList<>(Registries.JAVA_ITEMS.get().size());

         while (Registries.JAVA_ITEMS.get().size() >= mappings.size()) {
            mappings.add(ItemMapping.AIR);
         }

         Map<Item, ItemMapping> javaItemToMapping = new Object2ObjectOpenHashMap<>();
         List<CreativeItemData> creativeItems = new ArrayList<>();
         Set<String> noBlockDefinitions = new ObjectOpenHashSet<>();
         noBlockDefinitions.add("minecraft:structure_block");
         noBlockDefinitions.add("minecraft:structure_void");
         AtomicInteger creativeNetId = new AtomicInteger();
         CreativeItemRegistryPopulator.populate(palette, definitions, items, (itemBuilder, groupId) -> {
            ItemData item = itemBuilder.netId(creativeNetId.incrementAndGet()).build();
            creativeItems.add(new CreativeItemData(item, item.getNetId(), groupId));
            if (item.getBlockDefinition() != null) {
               String identifierx = item.getDefinition().getIdentifier();
               if (!blacklistedIdentifiers.containsKey(identifierx)) {
                  if (bedrockBlockIdOverrides.containsKey(identifierx)) {
                     bedrockBlockIdOverrides.remove(identifierx);
                     blacklistedIdentifiers.put(identifierx, item.getBlockDefinition().getRuntimeId());
                  } else {
                     bedrockBlockIdOverrides.put(identifierx, item.getBlockDefinition());
                  }
               }
            } else {
               noBlockDefinitions.add(item.getDefinition().getIdentifier());
            }
         });
         List<CreativeItemGroup> creativeItemGroups = new ObjectArrayList<>();
         Map<String, Integer> creativeGroupIds = new Object2IntOpenHashMap<>();
         Map<CreativeItemCategory, Integer> lastCreativeGroupIds = new Object2IntOpenHashMap<>();
         if (!GameProtocol.isPreCreativeInventoryRewrite(palette.protocolVersion())) {
            CreativeItemRegistryPopulator.readCreativeItemGroups(palette, creativeItems, creativeItemGroups, creativeGroupIds, lastCreativeGroupIds);
         }

         BlockMappings blockMappings = BlockRegistries.BLOCKS.forVersion(palette.protocolVersion());
         Set<Item> javaOnlyItems = new ObjectOpenHashSet<>();
         Collections.addAll(javaOnlyItems, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW, Items.KNOWLEDGE_BOOK, Items.DEBUG_STICK);
         if (!GeyserImpl.getInstance().config().gameplay().enableCustomContent()) {
            javaOnlyItems.add(Items.FURNACE_MINECART);
            if (!GeyserImpl.getInstance().config().gameplay().enableIntegratedPack()) {
               Collections.addAll(javaOnlyItems, Items.TEST_BLOCK, Items.TEST_INSTANCE_BLOCK);
            }
         }

         javaOnlyItems.addAll(palette.javaOnlyItems().keySet());
         Int2ObjectMap<String> customIdMappings = new Int2ObjectOpenHashMap<>();
         Set<Identifier> registeredCustomItems = new ObjectOpenHashSet<>();

         for (Entry<String, GeyserMappingItem> entry : items.entrySet()) {
            Item javaItem = Registries.JAVA_ITEM_IDENTIFIERS.get(entry.getKey());
            if (javaItem == null) {
               throw new RuntimeException("Extra item in mappings? " + entry.getKey());
            }

            Item replacementItem = palette.javaOnlyItems().get(javaItem);
            GeyserMappingItem mappingItem;
            if (replacementItem != null) {
               mappingItem = items.get(replacementItem.javaIdentifier());
            } else {
               mappingItem = palette.remapper().remap(javaItem, entry.getValue());
            }

            GeyserMappingItem entryMapping = entry.getValue();
            String bedrockIdentifier = mappingItem.getBedrockIdentifier();
            ItemDefinition definition = definitions.get(bedrockIdentifier);
            if (definition == null) {
               String lastKey = entry.getKey();

               for (int hops = 0; definition == null && hops < 8; hops++) {
                  String next = ItemFallbacks.get(lastKey);
                  GeyserMappingItem nextMapping = next == null ? null : items.get(next);
                  if (nextMapping == null) {
                     break;
                  }

                  Item nextItem = Registries.JAVA_ITEM_IDENTIFIERS.get(next);
                  GeyserMappingItem remapped = nextItem == null ? nextMapping : palette.remapper().remap(nextItem, nextMapping);
                  lastKey = next;
                  entryMapping = nextMapping;
                  mappingItem = remapped;
                  bedrockIdentifier = remapped.getBedrockIdentifier();
                  definition = definitions.get(bedrockIdentifier);
               }

               if (definition == null) {
                  String placeholder = entry.getValue().getFirstBlockRuntimeId() != null ? "minecraft:stone" : "minecraft:paper";
                  entryMapping = items.get(placeholder);
                  mappingItem = entryMapping;
                  bedrockIdentifier = entryMapping.getBedrockIdentifier();
                  definition = definitions.get(bedrockIdentifier);
               }

               if (definition == null) {
                  throw new RuntimeException("Missing Bedrock ItemDefinition in version " + palette.version() + " for mapping: " + mappingItem);
               }

               javaOnlyItems.add(javaItem);
               GeyserImpl.getInstance()
                  .getLogger()
                  .debug("Предмет " + entry.getKey() + " отсутствует в палитре " + palette.version() + ", используется " + bedrockIdentifier);
            }

            BlockDefinition bedrockBlock = null;
            Integer firstBlockRuntimeId = entryMapping.getFirstBlockRuntimeId();
            BlockDefinition customBlockItemOverride = null;
            if (firstBlockRuntimeId != null) {
               BlockDefinition blockOverride = bedrockBlockIdOverrides.get(bedrockIdentifier);
               CustomBlockData customBlockData = GameProtocol.is26_30orHigher(palette.protocolVersion())
                  ? BlockRegistries.CUSTOM_BLOCK_ITEM_OVERRIDES.getOrDefault(javaItem.javaIdentifier(), null)
                  : null;
               if (customBlockData != null && customBlockData.includedInCreativeInventory()) {
                  CustomBlockState customBlockState = customBlockData.defaultBlockState();
                  customBlockItemOverride = blockMappings.getCustomBlockStateDefinitions().getOrDefault(customBlockState, null);
               }

               if (blockOverride != null && customBlockItemOverride == null) {
                  bedrockBlock = blockOverride;
               } else {
                  int aValidBedrockBlockId = blacklistedIdentifiers.getOrDefault(
                     bedrockIdentifier, customBlockItemOverride != null ? customBlockItemOverride.getRuntimeId() : -1
                  );
                  if (aValidBedrockBlockId == -1 && customBlockItemOverride == null) {
                     if (!noBlockDefinitions.contains(entryMapping.getBedrockIdentifier())) {
                        bedrockBlock = blockMappings.getBedrockBlock(firstBlockRuntimeId);
                     }
                  } else {
                     NbtMapBuilder requiredBlockStatesBuilder = NbtMap.builder();
                     String correctBedrockIdentifier = blockMappings.getDefinition(aValidBedrockBlockId).getState().getString("name");
                     boolean firstPass = true;
                     int lastBlockRuntimeId = entryMapping.getLastBlockRuntimeId() == null ? firstBlockRuntimeId : entryMapping.getLastBlockRuntimeId();

                     for (int i = firstBlockRuntimeId; i <= lastBlockRuntimeId; i++) {
                        GeyserBedrockBlock bedrockBlockRuntimeId = blockMappings.getVanillaBedrockBlock(i);
                        NbtMap blockTag = bedrockBlockRuntimeId.getState();
                        String bedrockName = blockTag.getString("name");
                        if (bedrockName.equals(correctBedrockIdentifier)) {
                           NbtMap states = blockTag.getCompound("states");
                           if (firstPass) {
                              firstPass = false;
                              if (states.isEmpty()) {
                                 bedrockBlock = bedrockBlockRuntimeId;
                                 break;
                              }

                              requiredBlockStatesBuilder.putAll(states);
                           } else {
                              for (Entry<String, Object> nbtEntry : states.entrySet()) {
                                 Object value = requiredBlockStatesBuilder.get(nbtEntry.getKey());
                                 if (value != null && !nbtEntry.getValue().equals(value)) {
                                    requiredBlockStatesBuilder.remove(nbtEntry.getKey());
                                 }
                              }

                              if (requiredBlockStatesBuilder.isEmpty()) {
                                 break;
                              }
                           }
                        }
                     }

                     NbtMap requiredBlockStates = requiredBlockStatesBuilder.build();
                     if (bedrockBlock == null) {
                        for (GeyserBedrockBlock block : blockMappings.getBedrockRuntimeMap()) {
                           if (block != null) {
                              NbtMap blockTag = block.getState();
                              if (blockTag.getString("name").equals(correctBedrockIdentifier)) {
                                 NbtMap states = blockTag.getCompound("states");
                                 boolean valid = true;

                                 for (Entry<String, Object> nbtEntryx : requiredBlockStates.entrySet()) {
                                    if (!states.get(nbtEntryx.getKey()).equals(nbtEntryx.getValue())) {
                                       valid = false;
                                       break;
                                    }
                                 }

                                 if (valid) {
                                    bedrockBlock = block;
                                    break;
                                 }
                              }
                           }
                        }

                        if (bedrockBlock == null) {
                           throw new RuntimeException("Could not find a block match for " + entry.getKey());
                        }
                     }

                     if (customBlockItemOverride != null) {
                        bedrockBlock = customBlockItemOverride;
                     }

                     for (int j = 0; j < creativeItems.size(); j++) {
                        CreativeItemData itemData = creativeItems.get(j);
                        if (itemData.getItem().getDefinition().equals(definition)) {
                           if (itemData.getItem().getDamage() != 0) {
                              break;
                           }

                           NbtMap states = ((GeyserBedrockBlock)itemData.getItem().getBlockDefinition()).getState().getCompound("states");
                           boolean valid = true;

                           for (Entry<String, Object> nbtEntryxx : requiredBlockStates.entrySet()) {
                              if (!Objects.equals(states.get(nbtEntryxx.getKey()), nbtEntryxx.getValue())) {
                                 valid = false;
                                 break;
                              }
                           }

                           if (valid) {
                              if (customBlockItemOverride != null && customBlockData != null) {
                                 int customProtocolId = nextFreeBedrockId++;
                                 mappingItem = mappingItem.withBedrockData(customProtocolId);
                                 bedrockIdentifier = customBlockData.identifier();
                                 definition = new SimpleItemDefinition(bedrockIdentifier, customProtocolId, ItemVersion.DATA_DRIVEN, true, NbtMap.EMPTY);
                                 registry.put(customProtocolId, definition);
                                 customBlockItemDefinitions.put(customBlockData, definition);
                                 customIdMappings.put(customProtocolId, bedrockIdentifier);
                                 CreativeItemCategory category = customBlockData.creativeCategory() == null
                                    ? CreativeItemCategory.UNDEFINED
                                    : CreativeItemCategory.values()[customBlockData.creativeCategory().ordinal()];
                                 CreativeItemData newData = new CreativeItemData(
                                    itemData.getItem()
                                       .toBuilder()
                                       .definition(definition)
                                       .blockDefinition(bedrockBlock)
                                       .netId(itemData.getNetId())
                                       .count(1)
                                       .build(),
                                    itemData.getNetId(),
                                    getCreativeIndex(customBlockData.creativeGroup(), category, creativeGroupIds, lastCreativeGroupIds, creativeItemGroups)
                                 );
                                 creativeItems.set(j, newData);
                              } else {
                                 CreativeItemData creativeItemData = new CreativeItemData(
                                    itemData.getItem().toBuilder().blockDefinition(bedrockBlock).build(), itemData.getNetId(), itemData.getGroupId()
                                 );
                                 creativeItems.set(j, creativeItemData);
                              }
                              break;
                           }
                        }
                     }
                  }
               }
            }

            ItemMapping.ItemMappingBuilder mappingBuilder = ItemMapping.builder()
               .bedrockIdentifier(bedrockIdentifier.intern())
               .bedrockDefinition(definition)
               .bedrockData(mappingItem.getBedrockData())
               .bedrockBlockDefinition(bedrockBlock)
               .javaItem(javaItem);
            if (javaOnlyItems.contains(javaItem)) {
               mappingBuilder = mappingBuilder.translationString((javaItem instanceof BlockItem ? "block." : "item.") + entry.getKey().replace(":", "."));
               GeyserImpl.getInstance().getLogger().debug("Adding " + entry.getKey() + " as an item that needs to be translated.");
            }

            boolean containsOldMappings = false;
            Collection<CustomItemDefinition> customItemsToLoad = customItems.get(Identifier.of(javaItem.javaIdentifier()));
            SortedSetMultimap<Key, GeyserCustomMappingData> customItemDefinitions;
            if (!customItemsToLoad.isEmpty()) {
               customItemDefinitions = MultimapBuilder.hashKeys(customItemsToLoad.size())
                  .treeSetValues(new ItemRegistryPopulator.CustomItemDefinitionComparator())
                  .build();

               for (CustomItemDefinition customItem : customItemsToLoad) {
                  int customProtocolId = nextFreeBedrockId++;
                  Identifier customItemIdentifier = customItem.bedrockIdentifier();
                  if (registeredCustomItems.add(customItemIdentifier)) {
                     try {
                        GeyserCustomMappingData customMapping = CustomItemRegistryPopulator.registerCustomItem(
                           javaItem, mappingItem, customItem, customProtocolId, palette.protocolVersion, firstMappingsPass
                        );
                        if (customItem.bedrockOptions().creativeCategory() != CreativeCategory.NONE) {
                           CreativeItemData creativeItemData = new CreativeItemData(
                              ItemData.builder()
                                 .netId(creativeNetId.incrementAndGet())
                                 .definition(customMapping.itemDefinition())
                                 .blockDefinition(null)
                                 .count(1)
                                 .build(),
                              creativeNetId.get(),
                              getCreativeIndex(
                                 customItem.bedrockOptions().creativeGroup(),
                                 CreativeItemCategory.values()[customItem.bedrockOptions().creativeCategory().id()],
                                 creativeGroupIds,
                                 lastCreativeGroupIds,
                                 creativeItemGroups
                              )
                           );
                           creativeItems.add(creativeItemData);
                        }

                        if (customItem instanceof GeyserCustomItemDefinition customItemDefinition && customItemDefinition.isOldConvertedItem()) {
                           containsOldMappings = true;
                        }

                        componentItemData.add(customMapping.itemDefinition());
                        customItemDefinitions.put(MinecraftKey.identifierToKey(customItem.model()), customMapping);
                        registry.put(customMapping.integerId(), customMapping.itemDefinition());
                        customIdMappings.put(customMapping.integerId(), customItemIdentifier.toString());
                     } catch (InvalidItemComponentsException var69) {
                        if (firstMappingsPass) {
                           GeyserImpl.getInstance()
                              .getLogger()
                              .error("Not registering custom item (bedrock identifier=" + customItem.bedrockIdentifier() + ")!", var69);
                        }
                     }
                  } else if (firstMappingsPass) {
                     GeyserImpl.getInstance()
                        .getLogger()
                        .error("Custom item '" + customItemIdentifier + "' already exists and was registered again! Skipping...");
                  }
               }
            } else {
               customItemDefinitions = null;
            }

            mappingBuilder.customItemDefinitions(customItemDefinitions);
            mappingBuilder.containsV1Mappings(containsOldMappings);
            ItemMapping mapping = mappingBuilder.build();
            if (javaItem.javaIdentifier().contains("bucket") && !javaItem.javaIdentifier().contains("milk")) {
               buckets.add(definition);
            }

            mappings.set(javaItem.javaId(), mapping);
            javaItemToMapping.put(javaItem, mapping);
         }

         Int2ObjectMap<ItemMapping> lightBlocks = new Int2ObjectOpenHashMap<>();

         for (int ix = 0; ix <= Properties.LEVEL.high(); ix++) {
            ItemDefinition lightBlock = definitions.get("minecraft:light_block_" + ix);
            if (lightBlock == null) {
               break;
            }

            ItemMapping lightBlockEntry = ItemMapping.builder()
               .javaItem(Items.LIGHT)
               .bedrockIdentifier("minecraft:light_block_" + ix)
               .bedrockDefinition(lightBlock)
               .bedrockData(0)
               .bedrockBlockDefinition(null)
               .customItemDefinitions(null)
               .build();
            lightBlocks.put(lightBlock.getRuntimeId(), lightBlockEntry);
         }

         ItemDefinition lodestoneCompass = definitions.get("minecraft:lodestone_compass");
         if (lodestoneCompass == null) {
            throw new RuntimeException("Lodestone compass not found in item palette!");
         }

         ItemMapping lodestoneEntry = ItemMapping.builder()
            .javaItem(Items.COMPASS)
            .bedrockIdentifier("minecraft:lodestone_compass")
            .bedrockDefinition(lodestoneCompass)
            .bedrockData(0)
            .bedrockBlockDefinition(null)
            .customItemDefinitions(null)
            .build();
         IntSet nonVanillaCustomItemIds = new IntOpenHashSet();
         IntSet registeredJavaIds = new IntOpenHashSet();

         for (NonVanillaCustomItemDefinition customItemx : nonVanillaCustomItems.values()) {
            if (!registeredJavaIds.add(customItemx.javaId())) {
               throw new IllegalStateException("Custom item java id " + customItemx.javaId() + " already exists and was registered again!");
            }

            int customItemId = nextFreeBedrockId++;

            try {
               NonVanillaItemRegistration registration = CustomItemRegistryPopulator.registerCustomItem(
                  customItemx, customItemId, palette.protocolVersion, firstMappingsPass
               );
               ItemMapping mapping = registration.mapping();
               Item javaItemx = registration.javaItem();

               while (javaItemx.javaId() >= mappings.size()) {
                  mappings.add(ItemMapping.AIR);
               }

               mappings.set(javaItemx.javaId(), mapping);
               registry.put(customItemId, mapping.getBedrockDefinition());
               componentItemData.add(mapping.getBedrockDefinition());
               nonVanillaCustomItemIds.add(javaItemx.javaId());
               if (customItemx.bedrockOptions().creativeCategory() != CreativeCategory.NONE) {
                  CreativeItemData creativeItemData = new CreativeItemData(
                     ItemData.builder().definition(registration.mapping().getBedrockDefinition()).netId(creativeNetId.incrementAndGet()).count(1).build(),
                     creativeNetId.get(),
                     getCreativeIndex(
                        customItemx.bedrockOptions().creativeGroup(),
                        CreativeItemCategory.values()[customItemx.bedrockOptions().creativeCategory().id()],
                        creativeGroupIds,
                        lastCreativeGroupIds,
                        creativeItemGroups
                     )
                  );
                  creativeItems.add(creativeItemData);
               }
            } catch (InvalidItemComponentsException var68) {
               GeyserImpl.getInstance().getLogger().error("Not registering non-vanilla custom item (identifier=" + customItemx.identifier() + ")!", var68);
            }
         }

         Set<CustomBlockData> skullBlocks = new ObjectOpenHashSet<>();

         for (CustomSkull skull : BlockRegistries.CUSTOM_SKULLS.get().values()) {
            skullBlocks.add(skull.getCustomBlockData());
         }

         for (CustomBlockData customBlock : GameProtocol.is26_30orHigher(palette.protocolVersion())
            ? BlockRegistries.CUSTOM_BLOCKS.get()
            : new CustomBlockData[0]) {
            if (!customBlockItemDefinitions.containsKey(customBlock) && !(customBlock instanceof NonVanillaCustomBlockData)) {
               int customProtocolId = nextFreeBedrockId++;
               String identifier = customBlock.identifier();
               ItemDefinition definitionx = null;
               if (skullBlocks.contains(customBlock)) {
                  try {
                     definitionx = registerSkullItem(
                        identifier, items.get("minecraft:player_head"), customProtocolId, palette.protocolVersion, firstMappingsPass
                     );
                  } catch (InvalidItemComponentsException var64) {
                     GeyserImpl.getInstance().getLogger().error("Failed to register the item form of custom skull " + identifier + "!", var64);
                  }
               }

               if (definitionx == null) {
                  definitionx = new SimpleItemDefinition(identifier, customProtocolId, ItemVersion.NONE, false, null);
               }

               if (definitionx.isComponentBased()) {
                  componentItemData.add(definitionx);
               }

               registry.put(customProtocolId, definitionx);
               customBlockItemDefinitions.put(customBlock, definitionx);
               customIdMappings.put(customProtocolId, identifier);
               GeyserBedrockBlock bedrockBlockx = blockMappings.getCustomBlockStateDefinitions().getOrDefault(customBlock.defaultBlockState(), null);
               if (bedrockBlockx != null && customBlock.includedInCreativeInventory()) {
                  CreativeItemCategory category = customBlock.creativeCategory() == null
                     ? CreativeItemCategory.UNDEFINED
                     : CreativeItemCategory.values()[customBlock.creativeCategory().ordinal()];
                  CreativeItemData creativeItemData = new CreativeItemData(
                     ItemData.builder().definition(definitionx).blockDefinition(bedrockBlockx).netId(creativeNetId.incrementAndGet()).count(1).build(),
                     creativeNetId.get(),
                     getCreativeIndex(customBlock.creativeGroup(), category, creativeGroupIds, lastCreativeGroupIds, creativeItemGroups)
                  );
                  creativeItems.add(creativeItemData);
               }
            }
         }

         for (int jx = 0; jx < creativeItems.size(); jx++) {
            CreativeItemData itemData = creativeItems.get(jx);
            if (itemData.getItem().getDefinition().getIdentifier().equals("minecraft:firework_rocket")) {
               NbtMap tag = null;
               if (itemData.getItem().getTag() != null) {
                  DataComponents componentsx = new DataComponents(new HashMap<>());
                  Items.FIREWORK_ROCKET.translateNbtToJava(null, itemData.getItem().getTag(), componentsx, null);
                  BedrockItemBuilder builder = new BedrockItemBuilder();
                  Items.FIREWORK_ROCKET.translateComponentsToBedrock(null, componentsx, TooltipOptions.ALL_SHOWN, builder);
                  tag = builder.build();
               }

               creativeItems.set(
                  jx,
                  new CreativeItemData(
                     ItemData.builder()
                        .usingNetId(true)
                        .netId(itemData.getItem().getNetId())
                        .definition(itemData.getItem().getDefinition())
                        .tag(tag)
                        .count(itemData.getItem().getCount())
                        .build(),
                     itemData.getNetId(),
                     itemData.getGroupId()
                  )
               );
            }
         }

         ItemMappings itemMappings = ItemMappings.builder()
            .items(mappings.toArray(new ItemMapping[0]))
            .zeroBlockDefinitionRuntimeId(
               mappings.stream()
                  .filter(entry -> entry.isBlock() && entry.getBedrockBlockDefinition().getRuntimeId() == 0)
                  .map(itemMapping -> itemMapping.getBedrockDefinition().getRuntimeId())
                  .toArray(Integer[]::new)
            )
            .creativeItems(creativeItems)
            .creativeItemGroups(creativeItemGroups)
            .itemDefinitions(registry)
            .componentItemData(componentItemData)
            .storedItems(new StoredItemMappings(javaItemToMapping))
            .javaOnlyItems(javaOnlyItems)
            .buckets(buckets)
            .lightBlocks(lightBlocks)
            .lodestoneCompass(lodestoneEntry)
            .customIdMappings(customIdMappings)
            .nonVanillaCustomItemIds(nonVanillaCustomItemIds)
            .customBlockItemDefinitions(customBlockItemDefinitions)
            .build();
         Registries.ITEMS.register(Integer.valueOf(palette.protocolVersion()), itemMappings);
         firstMappingsPass = false;
      }
   }

   private static ItemDefinition registerSkullItem(
      String identifier, GeyserMappingItem playerHeadMapping, int protocolId, int protocolVersion, boolean firstMappingsPass
   ) throws InvalidItemComponentsException {
      CustomItemDefinition definition = new GeyserCustomItemDefinition.Builder(Identifier.of(identifier), Identifier.of("minecraft", "player_head"))
         .geyserComponent(GeyserItemDataComponents.BLOCK_PLACER, GeyserBlockPlacer.of(Identifier.of(identifier), true))
         .displayName("item.player_head.name")
         .bedrockOptions(CustomItemBedrockOptions.builder().creativeCategory(CreativeCategory.EQUIPMENT))
         .build();
      return CustomItemRegistryPopulator.registerCustomItem(Items.PLAYER_HEAD, playerHeadMapping, definition, protocolId, protocolVersion, firstMappingsPass)
         .itemDefinition();
   }

   private static NbtMap fromItemDefinitionToDataDriven(ItemDefinition definition, int maxStackSize, String texture, String displayName, boolean swing) {
      NbtMapBuilder builder = NbtMap.builder();
      builder.putString("name", definition.getIdentifier()).putInt("id", definition.getRuntimeId());
      NbtMapBuilder itemProperties = NbtMap.builder();
      NbtMapBuilder componentBuilder = NbtMap.builder();
      if (texture != null) {
         NbtMap iconMap = NbtMap.builder().putCompound("textures", NbtMap.builder().putString("default", texture).build()).build();
         itemProperties.putCompound("minecraft:icon", iconMap);
      }

      if (displayName != null) {
         componentBuilder.putCompound("minecraft:display_name", NbtMap.builder().putString("value", displayName).build());
      }

      itemProperties.putBoolean("allow_off_hand", true);
      itemProperties.putInt("max_stack_size", maxStackSize);
      componentBuilder.putCompound("item_properties", itemProperties.build());
      if (swing) {
         componentBuilder.putCompound("minecraft:throwable", NbtMap.builder().putBoolean("do_swing_animation", true).build());
         componentBuilder.putCompound("minecraft:projectile", NbtMap.builder().putString("projectile_entity", "minecraft:snowball").build());
      }

      builder.putCompound("components", componentBuilder.build());
      return builder.build();
   }

   public static int getCreativeIndex(
      String creativeGroup,
      CreativeItemCategory creativeItemCategory,
      Map<String, Integer> groupIndexes,
      Map<CreativeItemCategory, Integer> fallBacks,
      List<CreativeItemGroup> creativeItemGroups
   ) {
      if (fallBacks.isEmpty()) {
         return 0;
      } else if (creativeGroup != null && groupIndexes.containsKey(creativeGroup)) {
         return groupIndexes.get(creativeGroup);
      } else if (creativeItemCategory != null) {
         if (fallBacks.containsKey(creativeItemCategory)) {
            return fallBacks.get(creativeItemCategory);
         } else {
            creativeItemGroups.add(new CreativeItemGroup(creativeItemCategory, "", ItemData.AIR));
            fallBacks.put(creativeItemCategory, creativeItemGroups.size() - 1);
            return fallBacks.get(creativeItemCategory);
         }
      } else {
         return fallBacks.get(CreativeItemCategory.UNDEFINED);
      }
   }

   private static class CustomItemDefinitionComparator implements Comparator<GeyserCustomMappingData> {
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      public int compare(GeyserCustomMappingData firstData, GeyserCustomMappingData secondData) {
         CustomItemDefinition first = firstData.definition();
         CustomItemDefinition second = secondData.definition();
         if (first.equals(second)) {
            return 0;
         } else if (!first.model().equals(second.model())) {
            return first.bedrockIdentifier().toString().compareTo(second.bedrockIdentifier().toString());
         } else if (first.priority() != second.priority()) {
            return second.priority() - first.priority();
         } else if (first.predicates().size() != second.predicates().size()) {
            return second.predicates().size() - first.predicates().size();
         } else {
            for (MinecraftPredicate<? super ItemPredicateContext> predicate : first.predicates()) {
               if (predicate instanceof GeyserRangeDispatchPredicate) {
                  GeyserRangeDispatchPredicate var7 = (GeyserRangeDispatchPredicate)predicate;
                  GeyserRangeDispatchPredicate var10000 = var7;

                  GeyserRangeDispatchPredicate.GeyserRangeDispatchProperty rangeProperty;
                  int index;
                  boolean normalized;
                  double var23;
                  label87: {
                     label96: {
                        try {
                           var29 = var10000.rangeProperty();
                        } catch (Throwable var21) {
                           var28 = var21;
                           boolean var10001 = false;
                           break label96;
                        }

                        GeyserRangeDispatchPredicate.GeyserRangeDispatchProperty other = var29;
                        rangeProperty = other;
                        var10000 = var7;

                        try {
                           var31 = var10000.threshold();
                        } catch (Throwable var20) {
                           var28 = var20;
                           boolean var38 = false;
                           break label96;
                        }

                        var23 = var31;
                        var10000 = var7;

                        try {
                           var33 = var10000.index();
                        } catch (Throwable var19) {
                           var28 = var19;
                           boolean var39 = false;
                           break label96;
                        }

                        int var24 = var33;
                        index = var24;
                        var10000 = var7;

                        try {
                           var35 = var10000.normalized();
                        } catch (Throwable var18) {
                           var28 = var18;
                           boolean var40 = false;
                           break label96;
                        }

                        boolean var25 = var35;
                        normalized = var25;
                        var10000 = var7;

                        try {
                           var37 = var10000.negated();
                           break label87;
                        } catch (Throwable var17) {
                           var28 = var17;
                           boolean var41 = false;
                        }
                     }

                     Throwable var22 = var28;
                     throw new MatchException(var22.toString(), var22);
                  }

                  boolean var26 = var37;
                  Optional<GeyserRangeDispatchPredicate> other = second.predicates()
                     .stream()
                     .filter(GeyserRangeDispatchPredicate.class::isInstance)
                     .map(GeyserRangeDispatchPredicate.class::cast)
                     .filter(
                        otherPredicate -> otherPredicate.rangeProperty() == rangeProperty
                              && otherPredicate.index() == index
                              && otherPredicate.normalized() == normalized
                              && otherPredicate.negated() == var26
                     )
                     .findFirst();
                  if (other.isPresent()) {
                     double thresholdComparison = var26 ? var23 - other.get().threshold() : other.get().threshold() - var23;
                     if (thresholdComparison != 0.0) {
                        return thresholdComparison < 0.0 ? -1 : 1;
                     }
                  }
               }
            }

            return first.predicates().size() == second.predicates().size()
               ? first.bedrockIdentifier().toString().compareTo(second.bedrockIdentifier().toString())
               : second.predicates().size() - first.predicates().size();
         }
      }
   }

   static record PaletteVersion(
      String version, int protocolVersion, String creativeVersion, Map<Item, Item> javaOnlyItems, ItemRegistryPopulator.Remapper remapper
   ) {
      public PaletteVersion(String version, int protocolVersion) {
         this(version, protocolVersion, null, Collections.emptyMap(), (item, mapping) -> mapping);
      }

      public PaletteVersion(String version, int protocolVersion, Map<Item, Item> javaOnlyItems) {
         this(version, protocolVersion, null, javaOnlyItems, (item, mapping) -> mapping);
      }

      public PaletteVersion(String version, int protocolVersion, ItemRegistryPopulator.Remapper remapper) {
         this(version, protocolVersion, null, Collections.emptyMap(), remapper);
      }

      public PaletteVersion(String version, int protocolVersion, String creativeVersion) {
         this(version, protocolVersion, creativeVersion, Collections.emptyMap(), (item, mapping) -> mapping);
      }

      public PaletteVersion(String version, int protocolVersion, Map<Item, Item> javaOnlyItems, String creativeVersion) {
         this(version, protocolVersion, creativeVersion, javaOnlyItems, (item, mapping) -> mapping);
      }

      public String creativeVersion() {
         return this.creativeVersion == null ? this.version : this.creativeVersion;
      }
   }

   @FunctionalInterface
   interface Remapper {
      @NonNull
      GeyserMappingItem remap(Item item, GeyserMappingItem mapping);
   }
}
