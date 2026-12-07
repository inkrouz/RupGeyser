package org.geysermc.geyser.registry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeDefinitions;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.PotionMixData;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.entity.BedrockEntityDefinition;
import org.geysermc.geyser.entity.EntityTypeDefinition;
import org.geysermc.geyser.entity.GeyserEntityType;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponent;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.level.gamerule.GameRule;
import org.geysermc.geyser.level.gamerule.GameRules;
import org.geysermc.geyser.pack.ResourcePackHolder;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.loader.BiomeIdentifierRegistryLoader;
import org.geysermc.geyser.registry.loader.BlockEntityRegistryLoader;
import org.geysermc.geyser.registry.loader.ParticleTypesRegistryLoader;
import org.geysermc.geyser.registry.loader.PotionMixRegistryLoader;
import org.geysermc.geyser.registry.loader.ProviderRegistryLoader;
import org.geysermc.geyser.registry.loader.RegistryLoaders;
import org.geysermc.geyser.registry.loader.SoundEventsRegistryLoader;
import org.geysermc.geyser.registry.loader.SoundRegistryLoader;
import org.geysermc.geyser.registry.loader.SoundTranslatorRegistryLoader;
import org.geysermc.geyser.registry.loader.WaypointStyleLoader;
import org.geysermc.geyser.registry.mappings.MappingsType;
import org.geysermc.geyser.registry.populator.DataComponentRegistryPopulator;
import org.geysermc.geyser.registry.populator.ItemRegistryPopulator;
import org.geysermc.geyser.registry.populator.PacketRegistryPopulator;
import org.geysermc.geyser.registry.populator.TagRegistryPopulator;
import org.geysermc.geyser.registry.provider.ProviderSupplier;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.registry.type.ParticleMapping;
import org.geysermc.geyser.registry.type.SoundMapping;
import org.geysermc.geyser.registry.type.UtilMappings;
import org.geysermc.geyser.translator.level.block.entity.BlockEntityTranslator;
import org.geysermc.geyser.translator.level.event.LevelEventTranslator;
import org.geysermc.geyser.translator.sound.SoundInteractionTranslator;
import org.geysermc.geyser.translator.sound.SoundTranslator;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.LevelEvent;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ParticleType;

public final class Registries {
   private static boolean loaded = false;
   public static final SimpleMappedRegistry<Class<?>, ProviderSupplier> PROVIDERS = SimpleMappedRegistry.create(
      new IdentityHashMap(), ProviderRegistryLoader::new
   );
   public static final SimpleDeferredRegistry<NbtMap> BEDROCK_ENTITY_IDENTIFIERS = SimpleDeferredRegistry.create(
      "bedrock/entity_identifiers.dat", RegistryLoaders.NBT
   );
   public static final PacketTranslatorRegistry<BedrockPacket> BEDROCK_PACKET_TRANSLATORS = PacketTranslatorRegistry.create();
   public static final SimpleDeferredRegistry<NbtMap> BIOMES_NBT = SimpleDeferredRegistry.create("bedrock/biome_definitions.dat", RegistryLoaders.NBT);
   public static final SimpleDeferredRegistry<BiomeDefinitions> BIOMES = SimpleDeferredRegistry.create(
      "bedrock/stripped_biome_definitions.json", RegistryLoaders.BIOME_LOADER
   );
   public static final SimpleDeferredRegistry<Object2IntMap<String>> BIOME_IDENTIFIERS = SimpleDeferredRegistry.create(
      "mappings/biomes.json", BiomeIdentifierRegistryLoader::new
   );
   public static final SimpleMappedDeferredRegistry<BlockEntityType, BlockEntityTranslator> BLOCK_ENTITIES = SimpleMappedDeferredRegistry.create(
      "org.geysermc.geyser.translator.level.block.entity.BlockEntity", BlockEntityRegistryLoader::new
   );
   public static final SimpleMappedRegistry<String, EntityTypeDefinition<?>> JAVA_ENTITY_IDENTIFIERS = SimpleMappedRegistry.create(
      RegistryLoaders.empty(Object2ObjectOpenHashMap::new)
   );
   public static final SimpleMappedRegistry<GeyserEntityType, EntityTypeDefinition<?>> JAVA_ENTITY_TYPES = SimpleMappedRegistry.create(
      RegistryLoaders.empty(Reference2ObjectOpenHashMap::new)
   );
   public static final SimpleMappedRegistry<Identifier, BedrockEntityDefinition> BEDROCK_ENTITY_DEFINITIONS = SimpleMappedRegistry.create(
      RegistryLoaders.empty(Object2ObjectOpenHashMap::new)
   );
   public static final SimpleRegistry<Set<NbtMap>> BEDROCK_ENTITY_PROPERTIES = SimpleRegistry.create(RegistryLoaders.empty(HashSet::new));
   public static final PacketTranslatorRegistry<Packet> JAVA_PACKET_TRANSLATORS = PacketTranslatorRegistry.create();
   public static final ListRegistry<Item> JAVA_ITEMS = ListRegistry.create(RegistryLoaders.empty(ArrayList::new));
   public static final SimpleMappedRegistry<String, Item> JAVA_ITEM_IDENTIFIERS = SimpleMappedRegistry.create(
      RegistryLoaders.empty(Object2ObjectOpenHashMap::new)
   );
   public static final ListRegistry<DataComponents> DEFAULT_DATA_COMPONENTS = ListRegistry.create(RegistryLoaders.empty(ArrayList::new));
   public static final ListRegistry<List<ResolvableComponent<?>>> RESOLVABLE_DEFAULT_DATA_COMPONENTS = ListRegistry.create(
      RegistryLoaders.empty(ArrayList::new)
   );
   public static final VersionedRegistry<ItemMappings> ITEMS = VersionedRegistry.create(RegistryLoaders.empty(Int2ObjectOpenHashMap::new));
   public static final SimpleMappedDeferredRegistry<ParticleType, ParticleMapping> PARTICLES = SimpleMappedDeferredRegistry.create(
      "mappings/particles.json", ParticleTypesRegistryLoader::new
   );
   public static final VersionedDeferredRegistry<Set<PotionMixData>> POTION_MIXES = VersionedDeferredRegistry.create(
      VersionedRegistry::create, PotionMixRegistryLoader::new
   );
   public static final SimpleMappedDeferredRegistry<UUID, ResourcePackHolder> RESOURCE_PACKS = SimpleMappedDeferredRegistry.create(
      GeyserImpl.getInstance().packDirectory(), RegistryLoaders.RESOURCE_PACKS
   );
   public static final VersionedRegistry<Object2ObjectMap<int[], String>> TAGS = VersionedRegistry.create(RegistryLoaders.empty(Int2ObjectOpenHashMap::new));
   public static final SimpleMappedDeferredRegistry<String, SoundMapping> SOUNDS = SimpleMappedDeferredRegistry.create(
      "mappings/sounds.json", SoundRegistryLoader::new
   );
   public static final SimpleMappedDeferredRegistry<LevelEvent, LevelEventTranslator> SOUND_LEVEL_EVENTS = SimpleMappedDeferredRegistry.create(
      "mappings/effects.json", SoundEventsRegistryLoader::new
   );
   public static final SimpleMappedDeferredRegistry<SoundTranslator, SoundInteractionTranslator<?>> SOUND_TRANSLATORS = SimpleMappedDeferredRegistry.create(
      "org.geysermc.geyser.translator.sound.SoundTranslator", SoundTranslatorRegistryLoader::new
   );
   public static final ListDeferredRegistry<Key> GAME_MASTER_BLOCKS = ListDeferredRegistry.create(
      UtilMappings::gameMasterBlocks, RegistryLoaders.UTIL_MAPPINGS_KEYS
   );
   public static final ListDeferredRegistry<Key> DANGEROUS_BLOCK_ENTITIES = ListDeferredRegistry.create(
      UtilMappings::dangerousBlockEntities, RegistryLoaders.UTIL_MAPPINGS_KEYS
   );
   public static final ListDeferredRegistry<Key> DANGEROUS_ENTITIES = ListDeferredRegistry.create(
      UtilMappings::dangerousEntities, RegistryLoaders.UTIL_MAPPINGS_KEYS
   );
   public static final ListDeferredRegistry<Key> SUSPICIOUS_EFFECT_HOLDERS = ListDeferredRegistry.create(
      UtilMappings::suspiciousEffectHolders, RegistryLoaders.UTIL_MAPPINGS_KEYS
   );
   public static final SimpleMappedDeferredRegistry<Identifier, CustomWaypointStyle> WAYPOINT_STYLE_MAPPINGS = SimpleMappedDeferredRegistry.create(
      MappingsType.WAYPOINT_STYLES, WaypointStyleLoader::new
   );
   public static final SimpleMappedRegistry<Key, GameRule<?>> GAME_RULES = SimpleMappedRegistry.create(RegistryLoaders.empty(Object2ObjectOpenHashMap::new));

   public static void load() {
      if (!loaded) {
         loaded = true;
         DataComponentRegistryPopulator.load();
         BEDROCK_ENTITY_IDENTIFIERS.load();
         BIOMES_NBT.load();
         BIOMES.load();
         BIOME_IDENTIFIERS.load();
         BLOCK_ENTITIES.load();
         PARTICLES.load();
         SOUNDS.load();
         SOUND_LEVEL_EVENTS.load();
         SOUND_TRANSLATORS.load();
         GAME_MASTER_BLOCKS.load();
         DANGEROUS_BLOCK_ENTITIES.load();
         DANGEROUS_ENTITIES.load();
         SUSPICIOUS_EFFECT_HOLDERS.load();
         GameRules.init();
      }
   }

   public static void populate() {
      PacketRegistryPopulator.populate();
      ItemRegistryPopulator.populate();
      TagRegistryPopulator.populate();
      POTION_MIXES.load();
      NbtMapBuilder biomesNbt = NbtMap.builder();

      for (Entry<String, Object> entry : ((NbtMap)BIOMES_NBT.get()).entrySet()) {
         String key = entry.getKey();
         NbtMapBuilder value = ((NbtMap)entry.getValue()).toBuilder();
         value.remove("minecraft:consolidated_features");
         value.remove("minecraft:multinoise_generation_rules");
         value.remove("minecraft:surface_material_adjustments");
         value.remove("minecraft:surface_parameters");
         biomesNbt.put(key, value.build());
      }

      BIOMES_NBT.set(biomesNbt.build());
   }
}
