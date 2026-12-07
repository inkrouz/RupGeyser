package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;

public class TurtleEntity extends AnimalEntity {
   public TurtleEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setPregnant(BooleanEntityMetadata entityMetadata) {
      this.setFlag(EntityFlag.IS_PREGNANT, entityMetadata.getPrimitiveValue());
   }

   public void setLayingEgg(BooleanEntityMetadata entityMetadata) {
      this.setFlag(EntityFlag.LAYING_EGG, entityMetadata.getPrimitiveValue());
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.TURTLE_FOOD;
   }

   @Override
   protected float getAdultSize() {
      return super.getAdultSize() * 0.7F;
   }

   @Override
   protected float getBabySize() {
      return 0.15F;
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }
}
