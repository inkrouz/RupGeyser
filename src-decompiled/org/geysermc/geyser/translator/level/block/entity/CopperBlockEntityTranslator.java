package org.geysermc.geyser.translator.level.block.entity;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

@BlockEntity(
   type = {BlockEntityType.COPPER_GOLEM_STATUE}
)
public class CopperBlockEntityTranslator extends BlockEntityTranslator implements RequiresBlockState {
   @Override
   public void translateTag(GeyserSession session, NbtMapBuilder bedrockNbt, NbtMap javaNbt, BlockState blockState) {
      bedrockNbt.putBoolean("isMovable", false).putInt("Pose", translateCopperPose(blockState.getValue(Properties.COPPER_GOLEM_POSE)));
   }

   private static int translateCopperPose(String java) {
      return switch (java) {
         case "standing" -> 0;
         case "sitting" -> 1;
         case "running" -> 2;
         case "star" -> 3;
         default -> throw new IllegalStateException("Unexpected value for copper pose: " + java);
      };
   }
}
