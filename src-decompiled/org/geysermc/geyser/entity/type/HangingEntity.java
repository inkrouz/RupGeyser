package org.geysermc.geyser.entity.type;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;

public abstract class HangingEntity extends Entity {
   public HangingEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setDirectionMetadata(EntityMetadata<Direction, ?> direction) {
      this.setDirection(direction.getValue());
   }

   public abstract void setDirection(Direction direction);
}
