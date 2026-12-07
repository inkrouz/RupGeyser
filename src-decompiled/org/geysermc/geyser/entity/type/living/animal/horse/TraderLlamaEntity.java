package org.geysermc.geyser.entity.type.living.animal.horse;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class TraderLlamaEntity extends LlamaEntity {
   public TraderLlamaEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.metadata.put(EntityDataTypes.MARK_VARIANT, 1);
   }
}
