package org.geysermc.geyser.api.event.lifecycle;

import java.util.Collection;
import org.geysermc.event.Event;
import org.geysermc.geyser.api.entity.custom.CustomEntityDefinition;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@Experimental
@NonExtendable
public interface GeyserDefineEntitiesEvent extends Event {
   @Experimental
   Collection<GeyserEntityDefinition> entities();

   @Experimental
   Collection<CustomEntityDefinition> customEntities();

   @Experimental
   void register(CustomEntityDefinition definition);
}
