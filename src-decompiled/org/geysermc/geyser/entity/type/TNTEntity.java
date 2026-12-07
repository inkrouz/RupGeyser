package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class TNTEntity extends Entity implements Tickable {
   private int currentTick;

   public TNTEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setFuseLength(IntEntityMetadata entityMetadata) {
      this.currentTick = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.IGNITED, true);
      this.metadata.put(EntityDataTypes.FUSE_TIME, this.currentTick);
   }

   @Override
   public void tick() {
      if (this.currentTick != 0) {
         if (this.currentTick % 5 == 0) {
            this.metadata.put(EntityDataTypes.FUSE_TIME, this.currentTick);
            SetEntityDataPacket packet = new SetEntityDataPacket();
            packet.setRuntimeEntityId(this.geyserId);
            packet.getMetadata().put(EntityDataTypes.FUSE_TIME, this.currentTick);
            this.session.sendUpstreamPacket(packet);
         }

         this.currentTick--;
      }
   }
}
