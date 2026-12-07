package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects;

import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.bytes.Byte2FloatFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.bytes.Byte2ReferenceFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.chars.Char2FloatFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.chars.Char2ReferenceFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.doubles.Double2FloatFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.doubles.Double2ReferenceFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2ByteFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2CharFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2DoubleFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2IntFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2LongFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2ObjectFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2ReferenceFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.floats.Float2ShortFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2FloatFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ReferenceFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2FloatFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ReferenceFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.shorts.Short2FloatFunction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.shorts.Short2ReferenceFunction;

@FunctionalInterface
public interface Reference2FloatFunction<K> extends org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Function<K, Float>, ToDoubleFunction<K> {
   @Override
   default double applyAsDouble(K operand) {
      return (double)this.getFloat(operand);
   }

   default float put(K key, float value) {
      throw new UnsupportedOperationException();
   }

   float getFloat(Object var1);

   default float getOrDefault(Object key, float defaultValue) {
      float v;
      return (v = this.getFloat(key)) == this.defaultReturnValue() && !this.containsKey(key) ? defaultValue : v;
   }

   default float removeFloat(Object key) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   default Float put(K key, Float value) {
      boolean containsKey = this.containsKey(key);
      float v = this.put(key, value.floatValue());
      return containsKey ? v : null;
   }

   @Deprecated
   default Float get(Object key) {
      float v;
      return (v = this.getFloat(key)) == this.defaultReturnValue() && !this.containsKey(key) ? null : v;
   }

   @Deprecated
   default Float getOrDefault(Object key, Float defaultValue) {
      float v = this.getFloat(key);
      return v == this.defaultReturnValue() && !this.containsKey(key) ? defaultValue : v;
   }

   @Deprecated
   default Float remove(Object key) {
      return this.containsKey(key) ? this.removeFloat(key) : null;
   }

   default void defaultReturnValue(float rv) {
      throw new UnsupportedOperationException();
   }

   default float defaultReturnValue() {
      return 0.0F;
   }

   @Deprecated
   @Override
   default <T> Function<K, T> andThen(Function<? super Float, ? extends T> after) {
      return org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Function.super.andThen(after);
   }

   default Reference2ByteFunction<K> andThenByte(Float2ByteFunction after) {
      return k -> after.get(this.getFloat(k));
   }

   default Byte2FloatFunction composeByte(Byte2ReferenceFunction<K> before) {
      return k -> this.getFloat(before.get(k));
   }

   default Reference2ShortFunction<K> andThenShort(Float2ShortFunction after) {
      return k -> after.get(this.getFloat(k));
   }

   default Short2FloatFunction composeShort(Short2ReferenceFunction<K> before) {
      return k -> this.getFloat(before.get(k));
   }

   default Reference2IntFunction<K> andThenInt(Float2IntFunction after) {
      return k -> after.get(this.getFloat(k));
   }

   default Int2FloatFunction composeInt(Int2ReferenceFunction<K> before) {
      return k -> this.getFloat(before.get(k));
   }

   default Reference2LongFunction<K> andThenLong(Float2LongFunction after) {
      return k -> after.get(this.getFloat(k));
   }

   default Long2FloatFunction composeLong(Long2ReferenceFunction<K> before) {
      return k -> this.getFloat(before.get(k));
   }

   default Reference2CharFunction<K> andThenChar(Float2CharFunction after) {
      return k -> after.get(this.getFloat(k));
   }

   default Char2FloatFunction composeChar(Char2ReferenceFunction<K> before) {
      return k -> this.getFloat(before.get(k));
   }

   default Reference2FloatFunction<K> andThenFloat(Float2FloatFunction after) {
      return k -> after.get(this.getFloat(k));
   }

   default Float2FloatFunction composeFloat(Float2ReferenceFunction<K> before) {
      return k -> this.getFloat(before.get(k));
   }

   default Reference2DoubleFunction<K> andThenDouble(Float2DoubleFunction after) {
      return k -> after.get(this.getFloat(k));
   }

   default Double2FloatFunction composeDouble(Double2ReferenceFunction<K> before) {
      return k -> this.getFloat(before.get(k));
   }

   default <T> Reference2ObjectFunction<K, T> andThenObject(Float2ObjectFunction<? extends T> after) {
      return k -> (T)after.get(this.getFloat(k));
   }

   default <T> Object2FloatFunction<T> composeObject(Object2ReferenceFunction<? super T, ? extends K> before) {
      return k -> this.getFloat(before.get(k));
   }

   default <T> Reference2ReferenceFunction<K, T> andThenReference(Float2ReferenceFunction<? extends T> after) {
      return k -> (T)after.get(this.getFloat(k));
   }

   default <T> Reference2FloatFunction<T> composeReference(Reference2ReferenceFunction<? super T, ? extends K> before) {
      return k -> this.getFloat(before.get(k));
   }
}
