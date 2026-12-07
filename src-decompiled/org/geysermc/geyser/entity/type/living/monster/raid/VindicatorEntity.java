package org.geysermc.geyser.entity.type.living.monster.raid;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;

public class VindicatorEntity extends AbstractIllagerEntity {
   public VindicatorEntity(EntitySpawnContext context) {
      super(context);
      this.metadata.put(EntityDataTypes.TARGET_EID, this.session.getPlayerEntity().geyserId());
   }

   @Override
   public void setMobFlags(ByteEntityMetadata entityMetadata) {
      super.setMobFlags(entityMetadata);
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.ANGRY, (xd & 4) == 4);
   }

   @Override
   public boolean useArmSwingAttack() {
      return true;
   }
}
