package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;

public class SkeletonEntity extends AbstractSkeletonEntity {
   private boolean convertingToStray = false;

   public SkeletonEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setConvertingToStray(BooleanEntityMetadata entityMetadata) {
      this.convertingToStray = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.SHAKING, this.isShaking());
   }

   @Override
   protected boolean isShaking() {
      return this.convertingToStray;
   }
}
