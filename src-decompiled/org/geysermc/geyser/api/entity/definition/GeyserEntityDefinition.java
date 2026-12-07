package org.geysermc.geyser.api.entity.definition;

import java.util.List;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public interface GeyserEntityDefinition {
   @Experimental
   Identifier identifier();

   @Experimental
   List<GeyserEntityProperty<?>> properties();

   @Experimental
   boolean vanilla();

   @Experimental
   boolean registered();

   @Experimental
   static GeyserEntityDefinition of(Identifier identifier) {
      return GeyserApi.api().provider(GeyserEntityDefinition.class, identifier);
   }
}
