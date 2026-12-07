package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class DefaultBlockMinecartEntity extends MinecartEntity {
   public int customBlock = 0;
   public int customBlockOffset = 0;
   public boolean showCustomBlock = false;

   public DefaultBlockMinecartEntity(EntitySpawnContext context) {
      super(context);
      this.metadata.put(EntityDataTypes.CUSTOM_DISPLAY, (byte)1);
   }

   @Override
   public void spawnEntity() {
      this.updateDefaultBlockMetadata();
      super.spawnEntity();
   }

   @Override
   public void setCustomBlock(IntEntityMetadata entityMetadata) {
      this.customBlock = entityMetadata.getPrimitiveValue();
      this.showCustomBlock = entityMetadata.getPrimitiveValue() != 0;
      if (this.showCustomBlock) {
         this.metadata.put(EntityDataTypes.DISPLAY_BLOCK_STATE, this.session.getBlockMappings().getBedrockBlock(this.customBlock));
         this.metadata.put(EntityDataTypes.DISPLAY_OFFSET, this.customBlockOffset);
      } else {
         this.updateDefaultBlockMetadata();
      }
   }

   @Override
   public void setCustomBlockOffset(IntEntityMetadata entityMetadata) {
      this.customBlockOffset = entityMetadata.getPrimitiveValue();
      if (this.showCustomBlock) {
         this.metadata.put(EntityDataTypes.DISPLAY_OFFSET, this.customBlockOffset);
      }
   }

   public void updateDefaultBlockMetadata() {
   }
}
