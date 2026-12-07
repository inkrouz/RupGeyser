package org.geysermc.geyser.level.block.type;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.geysermc.geyser.session.GeyserSession;

public class MovingPistonBlock extends Block {
   public MovingPistonBlock(String javaIdentifier, Block.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   protected void sendBlockUpdatePacket(GeyserSession session, BlockState state, BlockDefinition definition, Vector3i position) {
   }
}
