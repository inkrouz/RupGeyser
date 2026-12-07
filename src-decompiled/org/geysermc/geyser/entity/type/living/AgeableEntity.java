package org.geysermc.geyser.entity.type.living;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;

public class AgeableEntity extends CreatureEntity {
   public AgeableEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setScale(this.getAdultSize());
   }

   public void setBaby(BooleanEntityMetadata entityMetadata) {
      boolean isBaby = entityMetadata.getPrimitiveValue();
      this.setScale(isBaby ? this.getBabySize() : this.getAdultSize());
      this.setFlag(EntityFlag.BABY, isBaby);
      this.setBoundingBoxHeight(this.javaDefinition.height() * (isBaby ? this.getBabySize() : this.getAdultSize()));
      this.setBoundingBoxWidth(this.javaDefinition.width() * (isBaby ? this.getBabySize() : this.getAdultSize()));
   }

   protected float getAdultSize() {
      return 1.0F;
   }

   protected float getBabySize() {
      return 0.5F;
   }

   public boolean isBaby() {
      return this.getFlag(EntityFlag.BABY);
   }
}
