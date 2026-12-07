package org.geysermc.geyser.api.entity.type;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.api.entity.data.GeyserEntityDataType;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.geysermc.geyser.api.entity.property.BatchPropertyUpdater;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jspecify.annotations.Nullable;

public interface GeyserEntity {
   @NonNegative
   int javaId();

   @Experimental
   @Positive
   long geyserId();

   @Experimental
   @Nullable
   UUID uuid();

   @Experimental
   GeyserEntityDefinition definition();

   @Experimental
   Vector3f position();

   @Experimental
   @Nullable
   GeyserEntity vehicle();

   @Experimental
   List<GeyserEntity> passengers();

   @Experimental
   @Nullable
   <T> T value(GeyserEntityDataType<T> dataType);

   @Experimental
   @Nullable
   <T> T override(GeyserEntityDataType<T> dataType);

   @Experimental
   <T> void override(GeyserEntityDataType<T> dataType, @Nullable T value);

   default <T> void updateProperty(GeyserEntityProperty<T> property, @Nullable T value) {
      this.updatePropertiesBatched(consumer -> consumer.update(property, value));
   }

   @Deprecated(
      since = "2.11.0"
   )
   default void updatePropertiesBatched(Consumer<BatchPropertyUpdater> consumer) {
      this.updatePropertiesBatched(consumer, false);
   }

   void updatePropertiesBatched(Consumer<BatchPropertyUpdater> consumer, boolean immediate);
}
