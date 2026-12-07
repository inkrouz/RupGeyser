package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class GuardianEntity extends MonsterEntity {
   public GuardianEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setGuardianTarget(IntEntityMetadata entityMetadata) {
      int entityId = entityMetadata.getPrimitiveValue();
      Entity entity = this.session.getEntityCache().getEntityByJavaId(entityId);
      if (entity != null) {
         this.metadata.put(EntityDataTypes.TARGET_EID, entity.geyserId());
      } else {
         this.metadata.put(EntityDataTypes.TARGET_EID, 0L);
      }
   }
}
