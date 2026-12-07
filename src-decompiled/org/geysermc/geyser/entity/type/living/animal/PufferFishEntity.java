package org.geysermc.geyser.entity.type.living.animal;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.AbstractFishEntity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class PufferFishEntity extends AbstractFishEntity {
   public PufferFishEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setPufferfishSize(IntEntityMetadata entityMetadata) {
      int puffsize = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.PUFFED_STATE, (byte)puffsize);
      this.metadata.put(EntityDataTypes.VARIANT, puffsize);
   }
}
