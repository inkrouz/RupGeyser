package org.geysermc.geyser.api.entity.data;

import java.util.List;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.Internal;

@Experimental
public abstract sealed class GeyserListEntityDataType<T> extends GeyserEntityDataType<List<T>> permits GeyserListEntityDataType.SimpleListType {
   @Internal
   GeyserListEntityDataType(Identifier identifier) {
      super(identifier, List.class);
   }

   @Experimental
   public abstract Class<T> listEntryClass();

   @Internal
   static <T> GeyserListEntityDataType<T> createList(Identifier identifier, Class<T> listEntryClass) {
      return new GeyserListEntityDataType.SimpleListType<>(identifier, listEntryClass);
   }

   @Internal
   static final class SimpleListType<T> extends GeyserListEntityDataType<T> {
      private final Class<T> listEntryClass;

      @Internal
      SimpleListType(Identifier identifier, Class<T> listEntryClass) {
         super(identifier);
         this.listEntryClass = listEntryClass;
      }

      @Override
      public Class<T> listEntryClass() {
         return this.listEntryClass;
      }
   }
}
