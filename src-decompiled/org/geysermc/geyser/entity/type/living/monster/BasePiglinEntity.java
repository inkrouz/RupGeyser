package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;

public class BasePiglinEntity extends MonsterEntity {
   private boolean isImmuneToZombification;

   public BasePiglinEntity(EntitySpawnContext context) {
      super(context);
      this.metadata.put(EntityDataTypes.BLOCK, this.session.getBlockMappings().getDefinition(1));
      this.setFlag(EntityFlag.SHAKING, this.isShaking());
   }

   @Override
   public void setMobFlags(ByteEntityMetadata entityMetadata) {
      super.setMobFlags(entityMetadata);
      byte xd = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.TARGET_EID, (xd & 4) == 4 ? this.session.getPlayerEntity().geyserId() : 0L);
   }

   public void setImmuneToZombification(BooleanEntityMetadata entityMetadata) {
      this.isImmuneToZombification = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.SHAKING, this.isShaking());
   }

   @Override
   protected boolean isShaking() {
      return !this.isImmuneToZombification && !this.session.getDimensionType().piglinSafe() || super.isShaking();
   }

   @Override
   public boolean useArmSwingAttack() {
      return true;
   }
}
