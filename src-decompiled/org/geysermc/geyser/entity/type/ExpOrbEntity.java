package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class ExpOrbEntity extends Entity {
   public ExpOrbEntity(EntitySpawnContext context) {
      super(context);
      this.metadata.put(EntityDataTypes.TRADE_EXPERIENCE, 1);
   }
}
