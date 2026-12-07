package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;

public class FallingBlockEntity extends Entity {
   public FallingBlockEntity(EntitySpawnContext context, int javaId) {
      super(context);
      this.metadata.put(EntityDataTypes.BLOCK, this.session.getBlockMappings().getBedrockBlock(javaId));
   }

   @Override
   public void setGravity(BooleanEntityMetadata entityMetadata) {
      super.setGravity(entityMetadata);
      this.setFlag(EntityFlag.NO_AI, entityMetadata.getPrimitiveValue());
   }
}
