package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class FoxEntity extends AnimalEntity {
   public FoxEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setFoxVariant(IntEntityMetadata entityMetadata) {
      this.metadata.put(EntityDataTypes.VARIANT, entityMetadata.getPrimitiveValue());
   }

   public void setFoxFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.SITTING, (xd & 1) == 1);
      this.setFlag(EntityFlag.SNEAKING, (xd & 4) == 4);
      this.setFlag(EntityFlag.INTERESTED, (xd & 8) == 8);
      this.setFlag(EntityFlag.SLEEPING, (xd & 32) == 32);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.FOX_FOOD;
   }
}
