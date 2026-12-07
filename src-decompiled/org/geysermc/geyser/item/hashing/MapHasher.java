package org.geysermc.geyser.item.hashing;

import com.google.common.hash.HashCode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import org.geysermc.geyser.GeyserImpl;
import org.jetbrains.annotations.VisibleForTesting;

public class MapHasher<Type> {
   @VisibleForTesting
   public static boolean debug = false;
   private final MinecraftHashEncoder encoder;
   private final Type object;
   private final Map<HashCode, HashCode> map;
   private final Map<String, Object> unhashed;

   MapHasher(Type object, MinecraftHashEncoder encoder) {
      this(object, encoder, new HashMap<>(), debug ? new HashMap<>() : null);
   }

   private MapHasher(Type object, MinecraftHashEncoder encoder, Map<HashCode, HashCode> map, Map<String, Object> unhashed) {
      this.encoder = encoder;
      this.object = object;
      this.map = map;
      this.unhashed = unhashed;
   }

   private MapHasher<Type> accept(String key, HashCode hash) {
      this.map.put(this.encoder.string(key), hash);
      return this;
   }

   public <Value> MapHasher<Type> acceptConstant(String key, MinecraftHasher<Value> hasher, Value value) {
      if (this.unhashed != null) {
         this.unhashed.put(key, value);
      }

      return this.accept(key, hasher.hash(value, this.encoder));
   }

   public <Value> MapHasher<Type> accept(String key, MinecraftHasher<Value> hasher, Function<Type, Value> extractor) {
      return this.acceptConstant(key, hasher, extractor.apply(this.object));
   }

   public <Value> MapHasher<Type> accept(String key, Function<Type, Value> extractor, MapBuilder<Value> builder) {
      MapHasher<Value> hasher = new MapHasher<>(extractor.apply(this.object), this.encoder);
      builder.apply(hasher);
      this.accept(key, hasher.build());
      return this;
   }

   public MapHasher<Type> accept(MapBuilder<Type> builder) {
      builder.apply(this);
      return this;
   }

   public <Value> MapHasher<Type> accept(MapBuilder<Value> builder, Function<Type, Value> extractor) {
      builder.apply(new MapHasher<>(extractor.apply(this.object), this.encoder, this.map, this.unhashed));
      return this;
   }

   public <Value> MapHasher<Type> accept(Function<Type, Value> extractor, Function<Value, MapBuilder<Type>> builderDispatcher) {
      builderDispatcher.apply(extractor.apply(this.object)).apply(this);
      return this;
   }

   public <Value> MapHasher<Type> optionalNullable(String key, MinecraftHasher<Value> hasher, Function<Type, Value> extractor) {
      return this.optionalPredicate(key, hasher, extractor, Objects::nonNull);
   }

   public <Value> MapHasher<Type> optional(String key, MinecraftHasher<Value> hasher, Function<Type, Optional<Value>> extractor) {
      Optional<Value> value = extractor.apply(this.object);
      value.ifPresent(v -> this.acceptConstant(key, hasher, (Value)v));
      return this;
   }

   public <Value> MapHasher<Type> optional(String key, MinecraftHasher<Value> hasher, Function<Type, Value> extractor, Value defaultValue) {
      return this.optionalPredicate(key, hasher, extractor, value -> !value.equals(defaultValue));
   }

   public <Value> MapHasher<Type> optionalTypePredicate(String key, MinecraftHasher<Value> hasher, Function<Type, Value> extractor, Predicate<Type> predicate) {
      if (predicate.test(this.object)) {
         this.accept(key, hasher, extractor);
      }

      return this;
   }

   public <Value> MapHasher<Type> optionalPredicate(String key, MinecraftHasher<Value> hasher, Function<Type, Value> extractor, Predicate<Value> predicate) {
      Value value = extractor.apply(this.object);
      if (predicate.test(value)) {
         this.acceptConstant(key, hasher, value);
      }

      return this;
   }

   public <Value> MapHasher<Type> acceptList(String key, MinecraftHasher<Value> valueHasher, Function<Type, List<Value>> extractor) {
      return this.acceptConstant(key, valueHasher.list(), extractor.apply(this.object));
   }

   public <Value> MapHasher<Type> optionalList(String key, MinecraftHasher<Value> valueHasher, Function<Type, List<Value>> extractor) {
      List<Value> list = extractor.apply(this.object);
      if (!list.isEmpty()) {
         this.acceptConstant(key, valueHasher.list(), list);
      }

      return this;
   }

   public HashCode build() {
      if (debug) {
         GeyserImpl.getInstance().getLogger().info("Building MapHasher with unhashed map: " + this.unhashed);
      }

      return this.encoder.map(this.map);
   }
}
