package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class ZombifiedPiglinEntity extends ZombieEntity {
   public ZombifiedPiglinEntity(EntitySpawnContext context) {
      super(context);
      this.setFlag(EntityFlag.FIRE_IMMUNE, true);
   }
}
