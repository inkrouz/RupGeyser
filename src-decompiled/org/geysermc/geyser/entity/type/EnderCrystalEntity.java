package org.geysermc.geyser.entity.type;

import java.util.Optional;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;

public class EnderCrystalEntity extends Entity {
   public EnderCrystalEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setFlag(EntityFlag.FIRE_IMMUNE, true);
   }

   public void setBlockTarget(EntityMetadata<Optional<Vector3i>, ?> entityMetadata) {
      Optional<Vector3i> optionalPos = entityMetadata.getValue();
      if (optionalPos.isPresent()) {
         this.metadata.put(EntityDataTypes.BLOCK_TARGET_POS, optionalPos.get());
      } else {
         this.metadata.put(EntityDataTypes.BLOCK_TARGET_POS, Vector3i.ZERO);
      }
   }
}
