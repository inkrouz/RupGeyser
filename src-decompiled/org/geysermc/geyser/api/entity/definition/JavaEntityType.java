package org.geysermc.geyser.api.entity.definition;

import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jspecify.annotations.Nullable;

@Experimental
public interface JavaEntityType {
   @Experimental
   Identifier identifier();

   @Experimental
   boolean vanilla();

   @Experimental
   float width();

   @Experimental
   float height();

   @Experimental
   default boolean is(Identifier javaIdentifier) {
      return this.identifier().equals(javaIdentifier);
   }

   @Experimental
   @Nullable
   GeyserEntityDefinition defaultBedrockDefinition();
}
