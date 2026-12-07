package org.geysermc.geyser.item.hashing;

import com.google.common.hash.HashCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;
import org.geysermc.geyser.entity.GeyserEntityType;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.geyser.item.hashing.data.ConsumeEffectType;
import org.geysermc.geyser.item.hashing.data.FireworkExplosionShape;
import org.geysermc.geyser.item.hashing.data.ItemContainerSlot;
import org.geysermc.geyser.item.hashing.data.entity.AxolotlVariant;
import org.geysermc.geyser.item.hashing.data.entity.FoxVariant;
import org.geysermc.geyser.item.hashing.data.entity.HorseVariant;
import org.geysermc.geyser.item.hashing.data.entity.LlamaVariant;
import org.geysermc.geyser.item.hashing.data.entity.MooshroomVariant;
import org.geysermc.geyser.item.hashing.data.entity.ParrotVariant;
import org.geysermc.geyser.item.hashing.data.entity.RabbitVariant;
import org.geysermc.geyser.item.hashing.data.entity.SalmonVariant;
import org.geysermc.geyser.item.hashing.data.entity.TropicalFishPattern;
import org.geysermc.geyser.item.hashing.data.entity.VillagerVariant;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.ModifierOperation;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.AdventureModePredicate;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BannerPatternLayer;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BeehiveOccupant;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ConsumeEffect;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponent;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Instrument;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemEnchantments;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.JukeboxSong;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.MobEffectDetails;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.MobEffectInstance;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.SuspiciousStewEffect;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.TypedEntityData;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Unit;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.AdventureModePredicate.BlockPredicate;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim.TrimMaterial;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim.TrimPattern;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BannerPatternLayer.BannerPattern;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BlocksAttacks.DamageReduction;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BlocksAttacks.ItemDamageFunction;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Consumable.ItemUseAnimation;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Fireworks.FireworkExplosion;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.Display;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.DisplayType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.Entry;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.EquipmentSlotGroup;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.KineticWeapon.Condition;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.SwingAnimation.Type;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ToolData.Rule;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.BuiltinSound;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.CustomSound;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.Sound;

public interface RegistryHasher<DirectType> extends MinecraftHasher<Integer> {
   RegistryHasher<?> BLOCK = registry(JavaRegistries.BLOCK);
   RegistryHasher<?> ITEM = registry(JavaRegistries.ITEM);
   RegistryHasher<?> ENTITY_TYPE = registry(JavaRegistries.ENTITY_TYPE);
   MinecraftHasher<EntityType> ENTITY_TYPE_KEY = IDENTIFIER.cast(type -> GeyserEntityType.of(type).identifier());
   MinecraftHasher<BlockEntityType> BLOCK_ENTITY_TYPE_KEY = enumRegistry();
   RegistryHasher<?> ENCHANTMENT = registry(JavaRegistries.ENCHANTMENT);
   RegistryHasher<?> ATTRIBUTE = enumIdRegistry(Builtin.values(), AttributeType::getIdentifier);
   MinecraftHasher<DataComponentType<?>> DATA_COMPONENT_TYPE = KEY.cast(DataComponentType::getKey);
   MinecraftHasher<Effect> EFFECT = enumRegistry();
   RegistryHasher<?> EFFECT_ID = enumIdRegistry(Effect.values());
   RegistryHasher<?> POTION = enumIdRegistry(Potion.values());
   RegistryHasher<?> VILLAGER_TYPE = enumIdRegistry(VillagerVariant.values());
   MinecraftHasher<BuiltinSound> BUILTIN_SOUND = KEY.cast(sound -> MinecraftKey.key(sound.getName()));
   MinecraftHasher<CustomSound> CUSTOM_SOUND = MinecraftHasher.mapBuilder(
      builder -> builder.accept("sound_id", KEY, sound -> MinecraftKey.key(sound.getName()))
            .optionalTypePredicate("range", FLOAT, CustomSound::getRange, CustomSound::isNewSystem)
   );
   MinecraftHasher<Sound> SOUND_EVENT = (sound, encoder) -> sound instanceof BuiltinSound builtin
         ? BUILTIN_SOUND.hash(builtin, encoder)
         : CUSTOM_SOUND.hash((CustomSound)sound, encoder);
   RegistryHasher<?> DAMAGE_TYPE = registry(JavaRegistries.DAMAGE_TYPE);
   MinecraftHasher<Instrument> DIRECT_INSTRUMENT = MinecraftHasher.mapBuilder(
      builder -> builder.accept("sound_event", SOUND_EVENT, Instrument::soundEvent)
            .accept("use_duration", FLOAT, Instrument::useDuration)
            .accept("range", FLOAT, Instrument::range)
            .accept("description", ComponentHasher.COMPONENT, Instrument::description)
   );
   RegistryHasher<Instrument> INSTRUMENT = registry(JavaRegistries.INSTRUMENT, DIRECT_INSTRUMENT);
   MinecraftHasher<TrimMaterial> DIRECT_TRIM_MATERIAL = MinecraftHasher.mapBuilder(
      builder -> builder.accept("asset_name", MinecraftHasher.STRING, TrimMaterial::assetBase)
            .optional("override_armor_assets", MinecraftHasher.map(KEY, STRING), TrimMaterial::assetOverrides, Map.of())
            .accept("description", ComponentHasher.COMPONENT, TrimMaterial::description)
   );
   RegistryHasher<TrimMaterial> TRIM_MATERIAL = registry(JavaRegistries.TRIM_MATERIAL, DIRECT_TRIM_MATERIAL);
   MinecraftHasher<TrimPattern> DIRECT_TRIM_PATTERN = MinecraftHasher.mapBuilder(
      builder -> builder.accept("asset_id", KEY, TrimPattern::assetId)
            .accept("description", ComponentHasher.COMPONENT, TrimPattern::description)
            .accept("decal", BOOL, TrimPattern::decal)
   );
   RegistryHasher<TrimPattern> TRIM_PATTERN = registry(JavaRegistries.TRIM_PATTERN, DIRECT_TRIM_PATTERN);
   MinecraftHasher<JukeboxSong> DIRECT_JUKEBOX_SONG = MinecraftHasher.mapBuilder(
      builder -> builder.accept("sound_event", SOUND_EVENT, JukeboxSong::soundEvent)
            .accept("description", ComponentHasher.COMPONENT, JukeboxSong::description)
            .accept("length_in_seconds", FLOAT, JukeboxSong::lengthInSeconds)
            .accept("comparator_output", INT, JukeboxSong::comparatorOutput)
   );
   RegistryHasher<JukeboxSong> JUKEBOX_SONG = registry(JavaRegistries.JUKEBOX_SONG, DIRECT_JUKEBOX_SONG);
   MinecraftHasher<BannerPattern> DIRECT_BANNER_PATTERN = MinecraftHasher.mapBuilder(
      builder -> builder.accept("asset_id", KEY, BannerPattern::getAssetId).accept("translation_key", STRING, BannerPattern::getTranslationKey)
   );
   RegistryHasher<BannerPattern> BANNER_PATTERN = registry(JavaRegistries.BANNER_PATTERN, DIRECT_BANNER_PATTERN);
   RegistryHasher<?> WOLF_VARIANT = registry(JavaRegistries.WOLF_VARIANT);
   RegistryHasher<?> WOLF_SOUND_VARIANT = registry(JavaRegistries.WOLF_SOUND_VARIANT);
   RegistryHasher<?> PIG_VARIANT = registry(JavaRegistries.PIG_VARIANT);
   RegistryHasher<?> PIG_SOUND_VARIANT = registry(JavaRegistries.PIG_SOUND_VARIANT);
   RegistryHasher<?> COW_VARIANT = registry(JavaRegistries.COW_VARIANT);
   RegistryHasher<?> COW_SOUND_VARIANT = registry(JavaRegistries.COW_SOUND_VARIANT);
   RegistryHasher<?> CHICKEN_VARIANT = registry(JavaRegistries.CHICKEN_VARIANT);
   RegistryHasher<?> CHICKEN_SOUND_VARIANT = registry(JavaRegistries.CHICKEN_SOUND_VARIANT);
   RegistryHasher<?> ZOMBIE_NAUTILUS_VARIANT = registry(JavaRegistries.ZOMBIE_NAUTILUS_VARIANT);
   RegistryHasher<?> FROG_VARIANT = registry(JavaRegistries.FROG_VARIANT);
   RegistryHasher<?> PAINTING_VARIANT = registry(JavaRegistries.PAINTING_VARIANT);
   RegistryHasher<?> CAT_VARIANT = registry(JavaRegistries.CAT_VARIANT);
   RegistryHasher<?> CAT_SOUND_VARIANT = registry(JavaRegistries.CAT_SOUND_VARIANT);
   MinecraftHasher<Integer> FOX_VARIANT = MinecraftHasher.fromIdEnum(FoxVariant.values());
   MinecraftHasher<Integer> SALMON_VARIANT = MinecraftHasher.fromIdEnum(SalmonVariant.values());
   MinecraftHasher<Integer> PARROT_VARIANT = MinecraftHasher.fromIdEnum(ParrotVariant.values());
   MinecraftHasher<Integer> TROPICAL_FISH_PATTERN = MinecraftHasher.<TropicalFishPattern>fromEnum().cast(TropicalFishPattern::fromPackedId);
   MinecraftHasher<Integer> MOOSHROOM_VARIANT = MinecraftHasher.fromIdEnum(MooshroomVariant.values());
   MinecraftHasher<Integer> RABBIT_VARIANT = MinecraftHasher.<RabbitVariant>fromEnum().cast(RabbitVariant::fromId);
   MinecraftHasher<Integer> HORSE_VARIANT = MinecraftHasher.fromIdEnum(HorseVariant.values());
   MinecraftHasher<Integer> LLAMA_VARIANT = MinecraftHasher.fromIdEnum(LlamaVariant.values());
   MinecraftHasher<Integer> AXOLOTL_VARIANT = MinecraftHasher.fromIdEnum(AxolotlVariant.values());
   MinecraftHasher<DataComponent<?, ?>> DATA_COMPONENT_KEY = MinecraftHasher.either(
      KEY, component -> component.getValue() == null ? null : component.getType().getKey(), KEY_REMOVAL, component -> component.getType().getKey()
   );
   MinecraftHasher<DataComponent<?, ?>> DATA_COMPONENT_VALUE = (component, encoder) -> {
      if (component.getValue() == null) {
         return UNIT.hash(Unit.INSTANCE, encoder);
      } else {
         MinecraftHasher hasher = DataComponentHashers.hasher(component.getType());
         return hasher.hash(component.getValue(), encoder);
      }
   };
   MinecraftHasher<DataComponents> DATA_COMPONENTS = MinecraftHasher.mapSet(DATA_COMPONENT_KEY, DATA_COMPONENT_VALUE)
      .cast(components -> components.getDataComponents().values());
   MinecraftHasher<ItemStack> ITEM_STACK = MinecraftHasher.mapBuilder(
      builder -> builder.accept("id", (MinecraftHasher<Integer>)ITEM, ItemStack::getId)
            .optional("count", INT, ItemStack::getAmount, 1)
            .optionalNullable("components", DATA_COMPONENTS, ItemStack::getDataComponentsPatch)
   );
   MapBuilder<MobEffectDetails> MOB_EFFECT_DETAILS = builder -> builder.optional("amplifier", BYTE, instance -> (byte)instance.getAmplifier(), (byte)0)
         .optional("duration", INT, MobEffectDetails::getDuration, 0)
         .optional("ambient", BOOL, MobEffectDetails::isAmbient, false)
         .optional("show_particles", BOOL, MobEffectDetails::isShowParticles, true)
         .accept("show_icon", BOOL, MobEffectDetails::isShowIcon);
   MinecraftHasher<MobEffectInstance> MOB_EFFECT_INSTANCE = MinecraftHasher.mapBuilder(
      builder -> builder.accept("id", EFFECT, MobEffectInstance::getEffect).accept(MOB_EFFECT_DETAILS, MobEffectInstance::getDetails)
   );
   MinecraftHasher<ModifierOperation> ATTRIBUTE_MODIFIER_OPERATION = MinecraftHasher.fromEnum(operation -> {
      return switch (operation) {
         case ADD -> "add_value";
         case ADD_MULTIPLIED_BASE -> "add_multiplied_base";
         case ADD_MULTIPLIED_TOTAL -> "add_multiplied_total";
      };
   });
   MinecraftHasher<ItemEnchantments> ITEM_ENCHANTMENTS = MinecraftHasher.map((MinecraftHasher<Integer>)ENCHANTMENT, MinecraftHasher.INT)
      .cast(ItemEnchantments::getEnchantments);
   MinecraftHasher<ItemContainerSlot> CONTAINER_SLOT = MinecraftHasher.mapBuilder(
      builder -> builder.accept("slot", INT, ItemContainerSlot::index).accept("item", ITEM_STACK, ItemContainerSlot::item)
   );
   MinecraftHasher<List<Optional<ItemStack>>> ITEM_CONTAINER_CONTENTS = CONTAINER_SLOT.list().cast(stacks -> {
      List<ItemContainerSlot> slots = new ArrayList<>();

      for (int i = 0; i < stacks.size(); i++) {
         Optional<ItemStack> stack = stacks.get(i);
         if (stack.isPresent()) {
            slots.add(new ItemContainerSlot(i, stack.get()));
         }
      }

      return slots;
   });
   MinecraftHasher<BlockPredicate> BLOCK_PREDICATE = MinecraftHasher.mapBuilder(
      builder -> builder.optionalNullable("blocks", BLOCK.holderSet(), BlockPredicate::getBlocks).optionalNullable("nbt", NBT_STRING, BlockPredicate::getNbt)
   );
   MinecraftHasher<AdventureModePredicate> ADVENTURE_MODE_PREDICATE = MinecraftHasher.either(
      BLOCK_PREDICATE,
      predicate -> predicate.getPredicates().size() == 1 ? predicate.getPredicates().getFirst() : null,
      BLOCK_PREDICATE.list(),
      AdventureModePredicate::getPredicates
   );
   MinecraftHasher<DisplayType> ATTRIBUTE_MODIFIER_DISPLAY_TYPE = MinecraftHasher.fromEnum();
   MinecraftHasher<Display> ATTRIBUTE_MODIFIER_DISPLAY = ATTRIBUTE_MODIFIER_DISPLAY_TYPE.dispatch(Display::getType, displayType -> {
      return switch (displayType) {
         case DEFAULT, HIDDEN -> MapBuilder.unit();
         case OVERRIDE -> builder -> builder.accept("value", ComponentHasher.COMPONENT, Display::getComponent);
      };
   });
   MinecraftHasher<Entry> ATTRIBUTE_MODIFIER_ENTRY = MinecraftHasher.mapBuilder(
      builder -> builder.accept("type", (MinecraftHasher<Integer>)ATTRIBUTE, Entry::getAttribute)
            .accept("id", KEY, entry -> entry.getModifier().getId())
            .accept("amount", DOUBLE, entry -> entry.getModifier().getAmount())
            .accept("operation", ATTRIBUTE_MODIFIER_OPERATION, entry -> entry.getModifier().getOperation())
            .optional("slot", EQUIPMENT_SLOT_GROUP, Entry::getSlot, EquipmentSlotGroup.ANY)
            .optionalPredicate("display", ATTRIBUTE_MODIFIER_DISPLAY, Entry::getDisplay, display -> display.getType() != DisplayType.DEFAULT)
   );
   MinecraftHasher<ItemUseAnimation> ITEM_USE_ANIMATION = MinecraftHasher.fromEnum();
   MinecraftHasher<ConsumeEffect> CONSUME_EFFECT = ConsumeEffectType.CONSUME_EFFECT_HASHER;
   MinecraftHasher<SuspiciousStewEffect> SUSPICIOUS_STEW_EFFECT = MinecraftHasher.mapBuilder(
      builder -> builder.accept("id", (MinecraftHasher<Integer>)EFFECT_ID, SuspiciousStewEffect::getMobEffectId)
            .optional("duration", INT, SuspiciousStewEffect::getDuration, 160)
   );
   MinecraftHasher<Rule> TOOL_RULE = MinecraftHasher.mapBuilder(
      builder -> builder.accept("blocks", BLOCK.holderSet(), Rule::getBlocks)
            .optionalNullable("speed", MinecraftHasher.FLOAT, Rule::getSpeed)
            .optionalNullable("correct_for_drops", MinecraftHasher.BOOL, Rule::getCorrectForDrops)
   );
   MinecraftHasher<DamageReduction> BLOCKS_ATTACKS_DAMAGE_REDUCTION = MinecraftHasher.mapBuilder(
      builder -> builder.optional("horizontal_blocking_angle", FLOAT, DamageReduction::horizontalBlockingAngle, 90.0F)
            .optionalNullable("type", DAMAGE_TYPE.holderSet(), DamageReduction::type)
            .accept("base", FLOAT, DamageReduction::base)
            .accept("factor", FLOAT, DamageReduction::factor)
   );
   MinecraftHasher<ItemDamageFunction> BLOCKS_ATTACKS_ITEM_DAMAGE_FUNCTION = MinecraftHasher.mapBuilder(
      builder -> builder.accept("threshold", FLOAT, ItemDamageFunction::threshold)
            .accept("base", FLOAT, ItemDamageFunction::base)
            .accept("factor", FLOAT, ItemDamageFunction::factor)
   );
   MinecraftHasher<Condition> KINETIC_WEAPON_CONDITION = MinecraftHasher.mapBuilder(
      builder -> builder.accept("max_duration_ticks", MinecraftHasher.INT, Condition::maxDurationTicks)
            .optional("min_speed", MinecraftHasher.FLOAT, Condition::minSpeed, 0.0F)
            .optional("min_relative_speed", MinecraftHasher.FLOAT, Condition::minRelativeSpeed, 0.0F)
   );
   MinecraftHasher<Type> SWING_ANIMATION_TYPE = MinecraftHasher.fromEnum();
   MinecraftHasher<ArmorTrim> ARMOR_TRIM = MinecraftHasher.mapBuilder(
      builder -> builder.accept("material", TRIM_MATERIAL.holder(), ArmorTrim::material).accept("pattern", TRIM_PATTERN.holder(), ArmorTrim::pattern)
   );
   MinecraftHasher<BannerPatternLayer> BANNER_PATTERN_LAYER = MinecraftHasher.mapBuilder(
      builder -> builder.accept("pattern", BANNER_PATTERN.holder(), BannerPatternLayer::getPattern).accept("color", DYE_COLOR, BannerPatternLayer::getColorId)
   );
   MinecraftHasher<Integer> FIREWORK_EXPLOSION_SHAPE = MinecraftHasher.fromIdEnum(FireworkExplosionShape.values());
   MinecraftHasher<FireworkExplosion> FIREWORK_EXPLOSION = MinecraftHasher.mapBuilder(
      builder -> builder.accept("shape", FIREWORK_EXPLOSION_SHAPE, FireworkExplosion::getShapeId)
            .optionalList("colors", INT, explosion -> IntStream.of(explosion.getColors()).boxed().toList())
            .optionalList("fade_colors", INT, explosion -> IntStream.of(explosion.getFadeColors()).boxed().toList())
            .optional("has_trail", BOOL, FireworkExplosion::isHasTrail, false)
            .optional("has_twinkle", BOOL, FireworkExplosion::isHasTwinkle, false)
   );
   MinecraftHasher<BeehiveOccupant> BEEHIVE_OCCUPANT = MinecraftHasher.mapBuilder(
      builder -> builder.accept(
               "entity_data",
               BeehiveOccupant::getEntityData,
               entityDataBuilder -> entityDataBuilder.accept("id", ENTITY_TYPE_KEY, TypedEntityData::type)
                     .accept(TypedEntityData::tag, MapBuilder.inlineNbtMap())
            )
            .accept("ticks_in_hive", INT, BeehiveOccupant::getTicksInHive)
            .accept("min_ticks_in_hive", INT, BeehiveOccupant::getMinTicksInHive)
   );

   static RegistryHasher<?> registry(JavaRegistryKey<?> registry) {
      MinecraftHasher<Integer> hasher = KEY.registryCast(registry::key);
      return hasher::hash;
   }

   static <DirectType> RegistryHasher<DirectType> registry(JavaRegistryKey<?> registry, MinecraftHasher<DirectType> directHasher) {
      return new RegistryHasher.RegistryHasherWithDirectHasher<>((MinecraftHasher<Integer>)registry(registry), directHasher);
   }

   default MinecraftHasher<Holder<DirectType>> holder() {
      if (this instanceof RegistryHasher.RegistryHasherWithDirectHasher<DirectType> withDirect) {
         return withDirect.holderHasher;
      } else {
         throw new IllegalStateException("Tried to create a holder hasher on a registry hasher that does not have a direct hasher specified");
      }
   }

   default MinecraftHasher<HolderSet> holderSet() {
      return (holder, encoder) -> {
         if (holder.getLocation() != null) {
            return TAG.hash(holder.getLocation(), encoder);
         } else if (holder.getHolders() != null) {
            return holder.getHolders().size() == 1 ? this.hash(holder.getHolders().getFirst(), encoder) : this.list().hash(holder.getHolders(), encoder);
         } else {
            throw new IllegalStateException("HolderSet must have either tag location or holders");
         }
      };
   }

   static <EnumConstant extends Enum<EnumConstant>> MinecraftHasher<EnumConstant> enumRegistry() {
      return KEY.cast(constant -> MinecraftKey.key(constant.name().toLowerCase(Locale.ROOT)));
   }

   static <EnumConstant extends Enum<EnumConstant>> RegistryHasher<?> enumIdRegistry(EnumConstant[] values) {
      return enumIdRegistry(values, constant -> MinecraftKey.key(constant.name().toLowerCase(Locale.ROOT)));
   }

   static <EnumConstant extends Enum<EnumConstant>> RegistryHasher<?> enumIdRegistry(EnumConstant[] values, Function<EnumConstant, Key> toKey) {
      MinecraftHasher<Integer> hasher = KEY.cast(i -> toKey.apply(values[i]));
      return hasher::hash;
   }

   public static class RegistryHasherWithDirectHasher<DirectType> implements RegistryHasher<DirectType> {
      private final MinecraftHasher<Integer> id;
      private final MinecraftHasher<Holder<DirectType>> holderHasher;

      public RegistryHasherWithDirectHasher(MinecraftHasher<Integer> id, MinecraftHasher<DirectType> direct) {
         this.id = id;
         this.holderHasher = (value, encoder) -> value.isId() ? this.hash(value.id(), encoder) : direct.hash(value.custom(), encoder);
      }

      public HashCode hash(Integer value, MinecraftHashEncoder encoder) {
         return this.id.hash(value, encoder);
      }
   }
}
