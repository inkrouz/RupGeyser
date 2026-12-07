package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class FurnaceMinecartEntity extends DefaultBlockMinecartEntity {
   private boolean hasFuel = false;

   public FurnaceMinecartEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setHasFuel(BooleanEntityMetadata entityMetadata) {
      this.hasFuel = entityMetadata.getPrimitiveValue();
      this.updateDefaultBlockMetadata();
   }

   @Override
   public void updateDefaultBlockMetadata() {
      BlockState furnace = Blocks.FURNACE.defaultBlockState().withValue(Properties.LIT, this.hasFuel);
      this.metadata.put(EntityDataTypes.DISPLAY_BLOCK_STATE, this.session.getBlockMappings().getBedrockBlock(furnace));
      this.metadata.put(EntityDataTypes.DISPLAY_OFFSET, 6);
   }

   @Override
   public InteractionResult interact(Hand hand) {
      return InteractionResult.SUCCESS;
   }
}
