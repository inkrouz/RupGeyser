package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;

public class VexEntity extends MonsterEntity {
   public VexEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setVexFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.TARGET_EID, (xd & 1) == 1 ? this.session.getPlayerEntity().geyserId() : 0L);
   }
}
