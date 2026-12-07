package org.geysermc.geyser.entity.type.living;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;

public class BatEntity extends AmbientEntity {
   public BatEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setBatFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.RESTING, (xd & 1) == 1);
   }
}
