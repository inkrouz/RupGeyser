package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.level.block.Blocks;

public class SpawnerMinecartEntity extends DefaultBlockMinecartEntity {
   public SpawnerMinecartEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void updateDefaultBlockMetadata() {
      this.metadata.put(EntityDataTypes.DISPLAY_BLOCK_STATE, this.session.getBlockMappings().getBedrockBlock(Blocks.SPAWNER.defaultBlockState()));
      this.metadata.put(EntityDataTypes.DISPLAY_OFFSET, 6);
   }
}
