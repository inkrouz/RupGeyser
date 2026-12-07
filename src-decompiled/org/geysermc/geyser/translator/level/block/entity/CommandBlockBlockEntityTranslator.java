package org.geysermc.geyser.translator.level.block.entity;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

@BlockEntity(
   type = {BlockEntityType.COMMAND_BLOCK}
)
public class CommandBlockBlockEntityTranslator extends BlockEntityTranslator implements RequiresBlockState {
   @Override
   public void translateTag(GeyserSession session, NbtMapBuilder bedrockNbt, NbtMap javaNbt, BlockState blockState) {
      if (javaNbt != null && javaNbt.size() >= 5) {
         bedrockNbt.putBoolean("conditionalMode", blockState.getValue(Properties.CONDITIONAL));
         bedrockNbt.putByte("conditionMet", javaNbt.getByte("conditionMet"));
         bedrockNbt.putByte("auto", javaNbt.getByte("auto"));
         bedrockNbt.putString("CustomName", MessageTranslator.convertMessageLenient(javaNbt.getString("CustomName"), session.locale()));
         bedrockNbt.putByte("powered", javaNbt.getByte("powered"));
         bedrockNbt.putString("Command", javaNbt.getString("Command"));
         bedrockNbt.putInt("SuccessCount", javaNbt.getInt("SuccessCount"));
         bedrockNbt.putByte("TrackOutput", javaNbt.getByte("TrackOutput"));
         bedrockNbt.putByte("UpdateLastExecution", javaNbt.getByte("UpdateLastExecution"));
         bedrockNbt.putLong("LastExecution", javaNbt.getLong("LastExecution"));
      }
   }
}
