package org.geysermc.geyser.entity.type.living.monster;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;

public class BreezeEntity extends MonsterEntity {
   public BreezeEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void setPose(Pose pose) {
      this.setFlag(EntityFlag.FACING_TARGET_TO_RANGE_ATTACK, pose == Pose.SHOOTING);
      this.setFlag(EntityFlag.JUMP_GOAL_JUMP, pose == Pose.INHALING);
      super.setPose(pose);
   }
}
