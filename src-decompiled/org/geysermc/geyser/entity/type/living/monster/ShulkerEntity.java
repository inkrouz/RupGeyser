package org.geysermc.geyser.entity.type.living.monster;

import java.util.EnumMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.GolemEntity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;

public class ShulkerEntity extends GolemEntity {
   public ShulkerEntity(EntitySpawnContext context) {
      super(context);
      this.setFlag(EntityFlag.BRIBED, true);
   }

   @Override
   public boolean shouldLerp() {
      return false;
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.metadata.put(EntityDataTypes.VARIANT, 16);
      this.setFlag(EntityFlag.COLLIDABLE, true);
      this.setFlag(EntityFlag.RENDER_WHEN_INVISIBLE, true);
   }

   @Override
   protected EnumMap<EntityFlag, Boolean> spectateHiddenFlags() {
      EnumMap<EntityFlag, Boolean> overridden = super.spectateHiddenFlags();
      overridden.put(EntityFlag.RENDER_WHEN_INVISIBLE, false);
      return overridden;
   }

   public void setAttachedFace(EntityMetadata<Direction, ?> entityMetadata) {
      Direction direction = entityMetadata.getValue();
      this.metadata.put(EntityDataTypes.SHULKER_ATTACH_FACE, direction.ordinal());
   }

   public void setShulkerHeight(ByteEntityMetadata entityMetadata) {
      int height = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.SHULKER_PEEK_AMOUNT, height);
   }

   public void setShulkerColor(ByteEntityMetadata entityMetadata) {
      byte color = entityMetadata.getPrimitiveValue();
      if (color == 16) {
         this.metadata.put(EntityDataTypes.VARIANT, 16);
      } else {
         this.metadata.put(EntityDataTypes.VARIANT, Math.abs(color - 15));
      }
   }

   @Override
   protected boolean isEnemy() {
      return true;
   }
}
