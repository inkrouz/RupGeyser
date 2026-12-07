package org.geysermc.geyser.entity.type.living.monster.raid;

import java.util.concurrent.TimeUnit;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class RavagerEntity extends RaidParticipantEntity {
   public RavagerEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public boolean useArmSwingAttack() {
      this.setFlag(EntityFlag.DELAYED_ATTACK, false);
      this.updateBedrockMetadata();
      this.session.scheduleInEventLoop(() -> {
         this.setFlag(EntityFlag.DELAYED_ATTACK, true);
         this.updateBedrockMetadata();
      }, 75L, TimeUnit.MILLISECONDS);
      return true;
   }
}
