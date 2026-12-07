package org.geysermc.geyser.translator.level.block.entity;

import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

@BlockEntity(
   type = {BlockEntityType.HANGING_SIGN}
)
public class HangingSignBlockEntityTranslator extends SignBlockEntityTranslator {
   @Override
   public int signWidthMax() {
      return 60;
   }
}
