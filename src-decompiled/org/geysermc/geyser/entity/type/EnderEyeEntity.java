package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class EnderEyeEntity extends Entity {
   public EnderEyeEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.metadata.put(EntityDataTypes.SCALE, 0.5F);
   }
}
