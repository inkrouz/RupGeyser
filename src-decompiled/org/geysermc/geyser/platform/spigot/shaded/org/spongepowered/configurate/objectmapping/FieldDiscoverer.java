package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.AnnotatedType;
import java.util.Objects;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.SerializationException;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.util.CheckedFunction;

public interface FieldDiscoverer<I> {
   static FieldDiscoverer<?> record() {
      return RecordFieldDiscoverer.INSTANCE;
   }

   static FieldDiscoverer<?> object(final CheckedFunction<AnnotatedType, Supplier<Object>, SerializationException> instanceFactory) {
      return new ObjectFieldDiscoverer(Objects.requireNonNull(instanceFactory, "instanceFactory"), null, false);
   }

   static FieldDiscoverer<?> object(
      final CheckedFunction<AnnotatedType, Supplier<Object>, SerializationException> instanceFactory, final String instanceUnavailableErrorMessage
   ) {
      Objects.requireNonNull(instanceUnavailableErrorMessage, "instanceUnavailableErrorMessage");
      return new ObjectFieldDiscoverer(Objects.requireNonNull(instanceFactory, "instanceFactory"), instanceUnavailableErrorMessage, false);
   }

   static FieldDiscoverer<?> instantiableObject(final CheckedFunction<AnnotatedType, Supplier<Object>, SerializationException> instanceFactory) {
      return new ObjectFieldDiscoverer(Objects.requireNonNull(instanceFactory, "instanceFactory"), null, true);
   }

   static FieldDiscoverer<?> emptyConstructorObject() {
      return ObjectFieldDiscoverer.EMPTY_CONSTRUCTOR_INSTANCE;
   }

   @Nullable
   <V> FieldDiscoverer.InstanceFactory<I> discover(AnnotatedType target, FieldDiscoverer.FieldCollector<I, V> collector) throws SerializationException;

   @FunctionalInterface
   public interface FieldCollector<I, V> {
      void accept(
         String name,
         AnnotatedType type,
         AnnotatedElement annotations,
         FieldData.Deserializer<I> deserializer,
         CheckedFunction<V, Object, Exception> serializer
      );
   }

   public interface InstanceFactory<I> {
      I begin();

      Object complete(I intermediate) throws SerializationException;

      boolean canCreateInstances();
   }

   public interface MutableInstanceFactory<I> extends FieldDiscoverer.InstanceFactory<I> {
      void complete(Object instance, I intermediate) throws SerializationException;
   }
}
