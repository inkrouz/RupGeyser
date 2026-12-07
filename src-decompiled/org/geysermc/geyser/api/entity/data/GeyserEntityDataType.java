package org.geysermc.geyser.api.entity.data;

import java.util.Objects;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.Internal;

@Experimental
public abstract sealed class GeyserEntityDataType<T> permits GeyserEntityDataType.SimpleType, GeyserListEntityDataType {
   private final Identifier identifier;
   private final Class<T> typeClass;

   @Internal
   GeyserEntityDataType(Identifier identifier, Class<T> typeClass) {
      this.identifier = Objects.requireNonNull(identifier);
      this.typeClass = Objects.requireNonNull(typeClass);
   }

   @Experimental
   public final Identifier identifier() {
      return this.identifier;
   }

   @Experimental
   public final Class<T> typeClass() {
      return this.typeClass;
   }

   @Experimental
   @Override
   public final boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return o instanceof GeyserEntityDataType<?> that ? this.identifier.equals(that.identifier) : false;
      }
   }

   @Experimental
   @Override
   public final int hashCode() {
      return this.identifier.hashCode();
   }

   @Experimental
   @Override
   public String toString() {
      return "GeyserEntityDataType{" + this.identifier + ", " + this.typeClass.getSimpleName() + "}";
   }

   @Internal
   static <T> GeyserEntityDataType<T> create(Identifier identifier, Class<T> typeClass) {
      return new GeyserEntityDataType.SimpleType<>(identifier, typeClass);
   }

   @Internal
   static final class SimpleType<T> extends GeyserEntityDataType<T> {
      @Internal
      SimpleType(Identifier identifier, Class<T> typeClass) {
         super(identifier, typeClass);
      }
   }
}
