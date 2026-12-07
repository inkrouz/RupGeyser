package org.geysermc.geyser.entity.type.living.monster;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.FlyingEntity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class PhantomEntity extends FlyingEntity {
   public PhantomEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setPhantomScale(IntEntityMetadata entityMetadata) {
      int size = entityMetadata.getPrimitiveValue();
      float modelScale = 1.0F + 0.15F * (float)size;
      float boundsScale = (1.0F + 0.2F * (float)size / this.javaDefinition.width()) / modelScale;
      this.setBoundingBoxWidth(boundsScale * this.javaDefinition.width());
      this.setBoundingBoxHeight(boundsScale * this.javaDefinition.height());
      this.setScale(modelScale);
   }

   @Override
   protected boolean isEnemy() {
      return true;
   }
}
