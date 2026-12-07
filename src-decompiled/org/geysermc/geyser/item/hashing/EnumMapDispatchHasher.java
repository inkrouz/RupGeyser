package org.geysermc.geyser.item.hashing;

import com.google.common.base.Suppliers;
import java.util.function.Function;
import java.util.function.Supplier;

public interface EnumMapDispatchHasher<DistinctType, ValueType> {
   DistinctType distinction();

   Class<? extends ValueType> valueTypeClass();

   MapBuilder<? extends ValueType> mapBuilder();

   static <Value, HasherEnum extends EnumMapDispatchHasher<?, Value>> MapBuilder<Value> dispatchFuzzy(Supplier<HasherEnum[]> hashersSupplier) {
      Supplier<HasherEnum[]> memoizedHashers = Suppliers.memoize(hashersSupplier::get);
      return builder -> builder.accept(Function.identity(), value -> {
            HasherEnum[] hashers = (HasherEnum[])((EnumMapDispatchHasher[])memoizedHashers.get());

            for (HasherEnum hasher : hashers) {
               if (hasher.valueTypeClass().isInstance(value)) {
                  return hasher.mapBuilder();
               }
            }

            throw new IllegalArgumentException("No hasher for value " + value);
         });
   }

   static <Value, HasherEnum extends Enum<HasherEnum> & EnumMapDispatchHasher<HasherEnum, Value>> MapBuilder<Value> dispatch(
      Supplier<HasherEnum[]> hashersSupplier
   ) {
      return dispatch("type", hashersSupplier);
   }

   static <Value, HasherEnum extends Enum<HasherEnum> & EnumMapDispatchHasher<HasherEnum, Value>> MapBuilder<Value> dispatch(
      String typeKey, Supplier<HasherEnum[]> hashersSupplier
   ) {
      return dispatch(typeKey, MinecraftHasher.fromEnum(), hashersSupplier);
   }

   static <Distinct, Value, HasherEnum extends EnumMapDispatchHasher<Distinct, Value>> MapBuilder<Value> dispatch(
      MinecraftHasher<Distinct> distinctHasher, Supplier<HasherEnum[]> hashersSupplier
   ) {
      return dispatch("type", distinctHasher, hashersSupplier);
   }

   static <Distinct, Value, HasherEnum extends EnumMapDispatchHasher<Distinct, Value>> MapBuilder<Value> dispatch(
      String distinctTypeKey, MinecraftHasher<Distinct> distinctHasher, Supplier<HasherEnum[]> hashersSupplier
   ) {
      Supplier<HasherEnum[]> memoizedHashers = Suppliers.memoize(hashersSupplier::get);
      MinecraftHasher<HasherEnum> enumDistinctHasher = distinctHasher.cast((Function<HasherEnum, Distinct>)(EnumMapDispatchHasher::distinction));
      return MapBuilder.dispatch(distinctTypeKey, enumDistinctHasher, value -> {
         HasherEnum[] hashers = (HasherEnum[])((EnumMapDispatchHasher[])memoizedHashers.get());

         for (HasherEnum hasher : hashers) {
            if (hasher.valueTypeClass().isInstance(value)) {
               return hasher;
            }
         }

         throw new IllegalArgumentException("No hasher for value " + value);
      }, hasher -> hasher.mapBuilder().cast());
   }
}
