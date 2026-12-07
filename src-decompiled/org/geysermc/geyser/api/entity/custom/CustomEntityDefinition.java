package org.geysermc.geyser.api.entity.custom;

import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public interface CustomEntityDefinition extends GeyserEntityDefinition {
   @Experimental
   @Override
   default boolean vanilla() {
      return false;
   }

   @Experimental
   static CustomEntityDefinition of(Identifier identifier) {
      if (identifier.vanilla()) {
         throw new IllegalArgumentException(
            "Custom entity identifiers cannot use the 'minecraft' namespace. Use a non-vanilla namespace, e.g. 'mymod:my_entity'."
         );
      } else {
         return GeyserApi.api().provider(CustomEntityDefinition.class, identifier);
      }
   }

   @Experimental
   static CustomEntityDefinition of(String identifier) {
      return of(Identifier.of(identifier));
   }
}
