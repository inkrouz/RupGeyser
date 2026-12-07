package org.geysermc.geyser.translator.level.block.entity;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;

public interface BedrockChunkWantsBlockEntityTag extends RequiresBlockState {
   NbtMap createTag(GeyserSession session, Vector3i position, BlockState blockState);
}
