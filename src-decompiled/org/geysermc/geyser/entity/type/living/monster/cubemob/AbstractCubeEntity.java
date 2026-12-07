package org.geysermc.geyser.entity.type.living.monster.cubemob;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.AgeableEntity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class AbstractCubeEntity extends AgeableEntity {
   public AbstractCubeEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setCubeScale(IntEntityMetadata entityMetadata) {
      this.setScale(0.1F + (float)entityMetadata.getPrimitiveValue());
   }
}
