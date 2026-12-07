package org.geysermc.geyser.entity.factory;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;

public interface EntityFactory<T extends Entity> {
   T create(EntitySpawnContext context);
}
