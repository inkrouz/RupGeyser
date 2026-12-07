package org.geysermc.geyser.item.hashing;

import java.util.function.Function;
import java.util.function.UnaryOperator;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;

@FunctionalInterface
public interface MapBuilder<Type> extends UnaryOperator<MapHasher<Type>> {
   default <Casted> MapBuilder<Casted> cast() {
      return builder -> builder.accept(this, casted -> (Type)casted);
   }

   static <Type> MapBuilder<Type> unit() {
      return builder -> builder;
   }

   static <Type, Dispatched> MapBuilder<Dispatched> dispatch(
      MinecraftHasher<Type> typeHasher, Function<Dispatched, Type> typeExtractor, Function<Type, MapBuilder<Dispatched>> hashDispatch
   ) {
      return dispatch("type", typeHasher, typeExtractor, hashDispatch);
   }

   static <Type, Dispatched> MapBuilder<Dispatched> dispatch(
      String typeKey, MinecraftHasher<Type> typeHasher, Function<Dispatched, Type> typeExtractor, Function<Type, MapBuilder<Dispatched>> mapDispatch
   ) {
      return builder -> builder.accept(typeKey, typeHasher, typeExtractor).accept(typeExtractor, mapDispatch);
   }

   static <Type> Function<NbtMap, MapBuilder<Type>> inlineNbtMap() {
      return map -> builder -> {
            for (String key : map.keySet()) {
               if (map.get(key) instanceof NbtList<?> list) {
                  builder.acceptConstant(key, MinecraftHasher.NBT_LIST, list);
               } else {
                  map.listenForByte(key, b -> builder.acceptConstant(key, MinecraftHasher.BYTE, b));
                  map.listenForShort(key, s -> builder.acceptConstant(key, MinecraftHasher.SHORT, s));
                  map.listenForInt(key, i -> builder.acceptConstant(key, MinecraftHasher.INT, i));
                  map.listenForLong(key, l -> builder.acceptConstant(key, MinecraftHasher.LONG, l));
                  map.listenForFloat(key, f -> builder.acceptConstant(key, MinecraftHasher.FLOAT, f));
                  map.listenForDouble(key, d -> builder.acceptConstant(key, MinecraftHasher.DOUBLE, d));
                  map.listenForString(key, s -> builder.acceptConstant(key, MinecraftHasher.STRING, s));
                  map.listenForCompound(key, compound -> builder.acceptConstant(key, MinecraftHasher.NBT_MAP, compound));
                  map.listenForByteArray(key, bytes -> builder.acceptConstant(key, MinecraftHasher.BYTE_ARRAY, bytes));
                  map.listenForIntArray(key, ints -> builder.acceptConstant(key, MinecraftHasher.INT_ARRAY, ints));
                  map.listenForLongArray(key, longs -> builder.acceptConstant(key, MinecraftHasher.LONG_ARRAY, longs));
               }
            }

            return builder;
         };
   }
}
