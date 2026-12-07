package org.geysermc.geyser.item.hashing;

import com.google.common.base.Suppliers;
import com.google.common.hash.HashCode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.inventory.item.DyeColor;
import org.geysermc.geyser.item.components.Rarity;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.registry.JavaRegistryProvider;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.auth.GameProfile.Property;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.GlobalPos;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Filterable;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Unit;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.EquipmentSlotGroup;

@FunctionalInterface
public interface MinecraftHasher<Type> {
   MinecraftHasher<Unit> UNIT = unit();
   MinecraftHasher<Byte> BYTE = (b, encoder) -> encoder.number(b);
   MinecraftHasher<Short> SHORT = (s, encoder) -> encoder.number(s);
   MinecraftHasher<Integer> INT = (i, encoder) -> encoder.number(i);
   MinecraftHasher<Long> LONG = (l, encoder) -> encoder.number(l);
   MinecraftHasher<Float> FLOAT = (f, encoder) -> encoder.number(f);
   MinecraftHasher<Double> DOUBLE = (d, encoder) -> encoder.number(d);
   MinecraftHasher<String> STRING = (s, encoder) -> encoder.string(s);
   MinecraftHasher<Boolean> BOOL = (b, encoder) -> encoder.bool(b);
   MinecraftHasher<byte[]> BYTE_ARRAY = (ints, encoder) -> encoder.byteArray(ints);
   MinecraftHasher<int[]> INT_ARRAY = (ints, encoder) -> encoder.intArray(ints);
   MinecraftHasher<long[]> LONG_ARRAY = (ints, encoder) -> encoder.longArray(ints);
   MinecraftHasher<NbtMap> NBT_MAP = (map, encoder) -> encoder.nbtMap(map);
   MinecraftHasher<NbtList<?>> NBT_LIST = (list, encoder) -> encoder.nbtList(list);
   MinecraftHasher<Vector3i> POS = INT_ARRAY.cast(pos -> new int[]{pos.getX(), pos.getY(), pos.getZ()});
   MinecraftHasher<Object> NBT_STRING = STRING.cast(MinecraftHasher::nbtObjectToCompressedString);
   MinecraftHasher<Key> KEY = STRING.cast(Key::asString);
   MinecraftHasher<Key> TAG = STRING.cast(key -> "#" + key.asString());
   MinecraftHasher<Key> KEY_REMOVAL = STRING.cast(key -> "!" + key.asString());
   MinecraftHasher<Identifier> IDENTIFIER = KEY.cast(MinecraftKey::identifierToKey);
   MinecraftHasher<UUID> UUID = INT_ARRAY.cast(uuid -> {
      long mostSignificant = uuid.getMostSignificantBits();
      long leastSignificant = uuid.getLeastSignificantBits();
      return new int[]{(int)(mostSignificant >> 32), (int)mostSignificant, (int)(leastSignificant >> 32), (int)leastSignificant};
   });
   MinecraftHasher<Property> GAME_PROFILE_PROPERTY = mapBuilder(
      builder -> builder.accept("name", STRING, Property::getName)
            .accept("value", STRING, Property::getValue)
            .optionalNullable("signature", STRING, Property::getSignature)
   );
   MinecraftHasher<ResolvableProfile> RESOLVABLE_PROFILE = mapBuilder(
      builder -> builder.optionalNullable("name", STRING, resolvableProfile -> resolvableProfile.getProfile().getName())
            .optionalNullable("id", UUID, resolvableProfile -> resolvableProfile.getProfile().getId())
            .optionalList("properties", GAME_PROFILE_PROPERTY, resolvableProfile -> resolvableProfile.getProfile().getProperties())
            .optionalNullable("texture", KEY, ResolvableProfile::getBody)
            .optionalNullable("cape", KEY, ResolvableProfile::getCape)
            .optionalNullable("elytra", KEY, ResolvableProfile::getElytra)
            .optional(
               "model",
               STRING,
               resolvableProfile -> Optional.ofNullable(resolvableProfile.getModel()).map(Enum::name).map(model -> model.toLowerCase(Locale.ROOT))
            )
   );
   MinecraftHasher<Integer> RARITY = fromIdEnum(Rarity.values(), Rarity::getName);
   MinecraftHasher<Integer> DYE_COLOR = fromIdEnum(DyeColor.values(), DyeColor::getJavaIdentifier);
   MinecraftHasher<EquipmentSlot> EQUIPMENT_SLOT = fromEnum(slot -> {
      return switch (slot) {
         case MAIN_HAND -> "mainhand";
         case OFF_HAND -> "offhand";
         case BOOTS -> "feet";
         case LEGGINGS -> "legs";
         case CHESTPLATE -> "chest";
         case HELMET -> "head";
         case BODY -> "body";
         case SADDLE -> "saddle";
      };
   });
   MinecraftHasher<EquipmentSlotGroup> EQUIPMENT_SLOT_GROUP = fromEnum(group -> {
      return switch (group) {
         case ANY -> "any";
         case MAIN_HAND -> "mainhand";
         case OFF_HAND -> "offhand";
         case HAND -> "hand";
         case FEET -> "feet";
         case LEGS -> "legs";
         case CHEST -> "chest";
         case HEAD -> "head";
         case ARMOR -> "armor";
         case BODY -> "body";
         case SADDLE -> "saddle";
      };
   });
   MinecraftHasher<GlobalPos> GLOBAL_POS = mapBuilder(
      builder -> builder.accept("dimension", KEY, GlobalPos::getDimension).accept("pos", POS, GlobalPos::getPosition)
   );

   HashCode hash(Type value, MinecraftHashEncoder encoder);

   default MinecraftHasher<List<Type>> list() {
      return (list, encoder) -> encoder.list(list.stream().map(element -> this.hash((Type)element, encoder)).toList());
   }

   default <Casted> MinecraftHasher<Casted> cast() {
      return this.cast(casted -> (Type)casted);
   }

   default <Casted> MinecraftHasher<Casted> cast(Function<Casted, Type> converter) {
      return (value, encoder) -> this.hash(converter.apply(value), encoder);
   }

   default <Casted> MinecraftHasher<Casted> registryCast(BiFunction<JavaRegistryProvider, Casted, Type> converter) {
      return (value, encoder) -> this.hash(converter.apply(encoder.registries(), value), encoder);
   }

   default <Dispatched> MinecraftHasher<Dispatched> dispatch(Function<Dispatched, Type> typeExtractor, Function<Type, MapBuilder<Dispatched>> hashDispatch) {
      return this.dispatch("type", typeExtractor, hashDispatch);
   }

   default <Dispatched> MinecraftHasher<Dispatched> dispatch(
      String typeKey, Function<Dispatched, Type> typeExtractor, Function<Type, MapBuilder<Dispatched>> mapDispatch
   ) {
      return mapBuilder(MapBuilder.dispatch(typeKey, this, typeExtractor, mapDispatch));
   }

   default MinecraftHasher<Filterable<Type>> filterable() {
      return mapBuilder(builder -> builder.accept("raw", this, Filterable::getRaw).optionalNullable("filtered", this, Filterable::getOptional));
   }

   static <Type> MinecraftHasher<Type> unit() {
      return (value, encoder) -> encoder.emptyMap();
   }

   static <Type> MinecraftHasher<Type> lazyInitialize(Supplier<MinecraftHasher<Type>> hasher) {
      Supplier<MinecraftHasher<Type>> memoized = Suppliers.memoize(hasher::get);
      return (value, encoder) -> memoized.get().hash(value, encoder);
   }

   static <EnumConstant extends Enum<EnumConstant>> MinecraftHasher<Integer> fromIdEnum(EnumConstant[] values) {
      return fromIdEnum(values, constant -> constant.name().toLowerCase(Locale.ROOT));
   }

   static <EnumConstant extends Enum<EnumConstant>> MinecraftHasher<Integer> fromIdEnum(EnumConstant[] values, Function<EnumConstant, String> toName) {
      return STRING.cast(id -> toName.apply(values[id]));
   }

   static <EnumConstant extends Enum<EnumConstant>> MinecraftHasher<EnumConstant> fromEnum() {
      return fromEnum(constant -> constant.name().toLowerCase(Locale.ROOT));
   }

   static <EnumConstant extends Enum<EnumConstant>> MinecraftHasher<EnumConstant> fromEnum(Function<EnumConstant, String> toName) {
      return STRING.cast(toName);
   }

   static <Type> MinecraftHasher<Type> mapBuilder(MapBuilder<Type> builder) {
      return (value, encoder) -> builder.apply(new MapHasher<>(value, encoder)).build();
   }

   static <K, V> MinecraftHasher<Map<K, V>> map(MinecraftHasher<K> keyHasher, MinecraftHasher<V> valueHasher) {
      return mapSet(keyHasher.cast(Entry::getKey), valueHasher.cast(Entry::getValue)).cast(Map::entrySet);
   }

   static <Type> MinecraftHasher<Collection<Type>> mapSet(MinecraftHasher<Type> keyHasher, MinecraftHasher<Type> valueHasher) {
      return (set, encoder) -> encoder.map(
            set.stream().collect(Collectors.toMap(value -> keyHasher.hash((Type)value, encoder), value -> valueHasher.hash((Type)value, encoder)))
         );
   }

   static <Type, First, Second> MinecraftHasher<Type> either(
      MinecraftHasher<First> firstHasher, Function<Type, First> firstExtractor, MinecraftHasher<Second> secondHasher, Function<Type, Second> secondExtractor
   ) {
      return (value, encoder) -> {
         First first = firstExtractor.apply(value);
         return first != null ? firstHasher.hash(first, encoder) : secondHasher.hash(secondExtractor.apply(value), encoder);
      };
   }

   static <Type> MinecraftHasher<Type> dispatch(Function<Type, MinecraftHasher<Type>> hashDispatch) {
      return (value, encoder) -> hashDispatch.apply(value).hash(value, encoder);
   }

   private static String nbtObjectToCompressedString(Object object) {
      if (object instanceof NbtMap map) {
         List<Entry<String, Object>> entries = new ArrayList<>(map.entrySet());
         entries.sort(Entry.comparingByKey());
         StringBuilder mapString = new StringBuilder("{");

         for (int i = 0; i < entries.size(); i++) {
            Entry<String, Object> entry = entries.get(i);
            if (entry.getKey().contains(" ")) {
               mapString.append('"').append(entry.getKey()).append('"');
            } else {
               mapString.append(entry.getKey());
            }

            mapString.append(':');
            mapString.append(nbtObjectToCompressedString(entry.getValue()));
            if (i < entries.size() - 1) {
               mapString.append(',');
            }
         }

         mapString.append('}');
         return mapString.toString();
      } else if (object instanceof NbtList<?> list) {
         StringBuilder listString = new StringBuilder("[");

         for (int i = 0; i < list.size(); i++) {
            listString.append(nbtObjectToCompressedString(list.get(i)));
            if (i < list.size() - 1) {
               listString.append(',');
            }
         }

         listString.append(']');
         return listString.toString();
      } else {
         return NbtUtils.toString(object).replaceAll("\\n *", "");
      }
   }
}
