package org.geysermc.geyser.entity.type.living.monster;

import java.util.EnumMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;

public class SpiderEntity extends MonsterEntity {
   public SpiderEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setFlag(EntityFlag.RENDER_WHEN_INVISIBLE, true);
   }

   @Override
   protected EnumMap<EntityFlag, Boolean> spectateHiddenFlags() {
      EnumMap<EntityFlag, Boolean> overridden = super.spectateHiddenFlags();
      overridden.put(EntityFlag.RENDER_WHEN_INVISIBLE, false);
      return overridden;
   }

   public void setSpiderFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.WALL_CLIMBING, (xd & 1) == 1);
   }
}
