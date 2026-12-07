package org.geysermc.geyser.session.cache.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDamageCause;
import org.geysermc.geyser.entity.GeyserEntityType;
import org.geysermc.geyser.entity.type.living.animal.FrogEntity;
import org.geysermc.geyser.entity.type.living.animal.TemperatureVariantAnimal;
import org.geysermc.geyser.entity.type.living.animal.nautilus.ZombieNautilusEntity;
import org.geysermc.geyser.entity.type.living.animal.tameable.CatEntity;
import org.geysermc.geyser.entity.type.living.animal.tameable.WolfEntity;
import org.geysermc.geyser.inventory.item.BannerPattern;
import org.geysermc.geyser.inventory.item.GeyserInstrument;
import org.geysermc.geyser.item.enchantment.Enchantment;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.level.JavaDimension;
import org.geysermc.geyser.level.JukeboxSong;
import org.geysermc.geyser.level.PaintingType;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.ListRegistry;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.dialog.Dialog;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim.TrimMaterial;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim.TrimPattern;

public class JavaRegistries {
   private static final List<JavaRegistryKey<?>> VALUES = new ArrayList<>();
   public static final JavaRegistryKey<Block> BLOCK = createHardcoded(
      "block",
      BlockRegistries.JAVA_BLOCKS,
      Block::javaId,
      Block::javaIdentifier,
      key -> BlockRegistries.JAVA_BLOCKS.get().stream().filter(block -> block.javaIdentifier().equals(key)).findFirst()
   );
   public static final JavaRegistryKey<Item> ITEM = createHardcoded(
      "item", Registries.JAVA_ITEMS, Item::javaId, Item::javaKey, key -> Optional.ofNullable(Registries.JAVA_ITEM_IDENTIFIERS.get(key.asString()))
   );
   public static JavaRegistryKey<GeyserEntityType> ENTITY_TYPE = create("entity_type", new JavaRegistries.EntityTypeLookup());
   public static final JavaRegistryKey<ChatType> CHAT_TYPE = create("chat_type");
   public static final JavaRegistryKey<JavaDimension> DIMENSION_TYPE = create("dimension_type");
   public static final JavaRegistryKey<Integer> BIOME = create("worldgen/biome");
   public static final JavaRegistryKey<Enchantment> ENCHANTMENT = create("enchantment");
   public static final JavaRegistryKey<BannerPattern> BANNER_PATTERN = create("banner_pattern");
   public static final JavaRegistryKey<GeyserInstrument> INSTRUMENT = create("instrument");
   public static final JavaRegistryKey<JukeboxSong> JUKEBOX_SONG = create("jukebox_song");
   public static final JavaRegistryKey<PaintingType> PAINTING_VARIANT = create("painting_variant");
   public static final JavaRegistryKey<TrimMaterial> TRIM_MATERIAL = create("trim_material");
   public static final JavaRegistryKey<TrimPattern> TRIM_PATTERN = create("trim_pattern");
   public static final JavaRegistryKey<EntityDamageCause> DAMAGE_TYPE = create("damage_type");
   public static final JavaRegistryKey<Dialog> DIALOG = create("dialog");
   public static final JavaRegistryKey<RegistryUnit> WORLD_CLOCK = create("world_clock");
   public static final JavaRegistryKey<CatEntity.BuiltInVariant> CAT_VARIANT = create("cat_variant");
   public static final JavaRegistryKey<RegistryUnit> CAT_SOUND_VARIANT = create("cat_sound_variant");
   public static final JavaRegistryKey<FrogEntity.BuiltInVariant> FROG_VARIANT = create("frog_variant");
   public static final JavaRegistryKey<WolfEntity.BuiltInVariant> WOLF_VARIANT = create("wolf_variant");
   public static final JavaRegistryKey<RegistryUnit> WOLF_SOUND_VARIANT = create("wolf_sound_variant");
   public static final JavaRegistryKey<TemperatureVariantAnimal.BuiltInVariant> PIG_VARIANT = create("pig_variant");
   public static final JavaRegistryKey<RegistryUnit> PIG_SOUND_VARIANT = create("pig_sound_variant");
   public static final JavaRegistryKey<TemperatureVariantAnimal.BuiltInVariant> COW_VARIANT = create("cow_variant");
   public static final JavaRegistryKey<RegistryUnit> COW_SOUND_VARIANT = create("cow_sound_variant");
   public static final JavaRegistryKey<TemperatureVariantAnimal.BuiltInVariant> CHICKEN_VARIANT = create("chicken_variant");
   public static final JavaRegistryKey<RegistryUnit> CHICKEN_SOUND_VARIANT = create("chicken_sound_variant");
   public static final JavaRegistryKey<ZombieNautilusEntity.BuiltInVariant> ZOMBIE_NAUTILUS_VARIANT = create("zombie_nautilus_variant");

   private static <T> JavaRegistryKey<T> create(String key, JavaRegistryKey.RegistryLookup<T> registryLookup) {
      JavaRegistryKey<T> registry = new JavaRegistryKey<>(MinecraftKey.key(key), registryLookup);
      VALUES.add(registry);
      return registry;
   }

   private static <T> JavaRegistryKey<T> createHardcoded(
      String key,
      ListRegistry<T> registry,
      JavaRegistries.RegistryNetworkMapper<T> networkSerializer,
      JavaRegistries.RegistryObjectIdentifierMapper<T> objectIdentifierMapper,
      JavaRegistries.RegistryIdentifierObjectMapper<T> identifierObjectMapper
   ) {
      return createHardcoded(key, registry.get(), networkSerializer, objectIdentifierMapper, identifierObjectMapper);
   }

   private static <T> JavaRegistryKey<T> createHardcoded(
      String key,
      List<T> registry,
      JavaRegistries.RegistryNetworkMapper<T> networkSerializer,
      JavaRegistries.RegistryObjectIdentifierMapper<T> objectIdentifierMapper,
      JavaRegistries.RegistryIdentifierObjectMapper<T> identifierObjectMapper
   ) {
      return create(key, new JavaRegistries.HardcodedLookup<>(registry, networkSerializer, objectIdentifierMapper, identifierObjectMapper));
   }

   private static <T> JavaRegistryKey<T> create(String key) {
      return create(key, new JavaRegistries.RegistryCacheLookup<>());
   }

   @Nullable
   public static JavaRegistryKey<?> fromKey(Key registryKey) {
      for (JavaRegistryKey<?> registry : VALUES) {
         if (registry.registryKey().equals(registryKey)) {
            return registry;
         }
      }

      return null;
   }

   private static record EntityTypeLookup() implements JavaRegistryKey.RegistryLookup<GeyserEntityType> {
      @Override
      public Optional<RegistryEntryData<GeyserEntityType>> entry(JavaRegistryProvider registries, JavaRegistryKey<GeyserEntityType> registry, int networkId) {
         return lookup(GeyserEntityType::of, networkId);
      }

      @Override
      public Optional<RegistryEntryData<GeyserEntityType>> entry(JavaRegistryProvider registries, JavaRegistryKey<GeyserEntityType> registry, Key key) {
         return lookup(GeyserEntityType::of, key);
      }

      public Optional<RegistryEntryData<GeyserEntityType>> entry(
         JavaRegistryProvider registries, JavaRegistryKey<GeyserEntityType> registry, GeyserEntityType object
      ) {
         return lookup(Function.identity(), object);
      }

      private static <T> Optional<RegistryEntryData<GeyserEntityType>> lookup(Function<T, GeyserEntityType> getter, T value) {
         GeyserEntityType type = getter.apply(value);
         return type != null && !type.isUnregistered() ? Optional.of(wrap(type)) : Optional.empty();
      }

      private static RegistryEntryData<GeyserEntityType> wrap(GeyserEntityType type) {
         return new RegistryEntryData<>(type.mcpl().ordinal(), MinecraftKey.identifierToKey(type.identifier()), type);
      }
   }

   private static record HardcodedLookup<T>(
      List<T> registry,
      JavaRegistries.RegistryNetworkMapper<T> networkMapper,
      JavaRegistries.RegistryObjectIdentifierMapper<T> objectIdentifierMapper,
      JavaRegistries.RegistryIdentifierObjectMapper<T> identifierObjectMapper
   ) implements JavaRegistryKey.RegistryLookup<T> {
      @Override
      public Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registryKey, int networkId) {
         return Optional.<Object>ofNullable(this.registry.get(networkId))
            .map(value -> new RegistryEntryData<>(networkId, Objects.requireNonNull(this.objectIdentifierMapper.get((T)value)), (T)value));
      }

      @Override
      public Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registryKey, Key key) {
         Optional<T> object = this.identifierObjectMapper.get(key);
         return object.map(value -> new RegistryEntryData<>(this.networkMapper.get((T)value), key, (T)value));
      }

      @Override
      public Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registryKey, T object) {
         int id = this.networkMapper.get(object);
         return Optional.<Object>ofNullable(this.registry.get(id))
            .map(value -> new RegistryEntryData<>(id, Objects.requireNonNull(this.objectIdentifierMapper.get((T)value)), (T)value));
      }
   }

   private static class RegistryCacheLookup<T> implements JavaRegistryKey.RegistryLookup<T> {
      @Override
      public Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registryKey, int networkId) {
         return registries.registry(registryKey).entryById(networkId);
      }

      @Override
      public Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registryKey, Key key) {
         return registries.registry(registryKey).entryByKey(key);
      }

      @Override
      public Optional<RegistryEntryData<T>> entry(JavaRegistryProvider registries, JavaRegistryKey<T> registryKey, T object) {
         return registries.registry(registryKey).entryByValue(object);
      }
   }

   @FunctionalInterface
   interface RegistryIdentifierObjectMapper<T> {
      Optional<T> get(Key key);
   }

   @FunctionalInterface
   interface RegistryNetworkMapper<T> {
      int get(T object);
   }

   @FunctionalInterface
   interface RegistryObjectIdentifierMapper<T> {
      Key get(T object);
   }
}
