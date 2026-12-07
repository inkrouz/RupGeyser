package org.geysermc.geyser.entity.type.living.animal.tameable;

import java.util.Optional;
import java.util.UUID;
import lombok.Generated;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.living.animal.AnimalEntity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;

public abstract class TameableEntity extends AnimalEntity {
   protected long ownerBedrockId;

   public TameableEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setTameableFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.SITTING, (xd & 1) == 1);
      this.setFlag(EntityFlag.ANGRY, (xd & 2) == 2);
      this.setFlag(EntityFlag.TAMED, (xd & 4) == 4);
   }

   public void setOwner(EntityMetadata<Optional<UUID>, ?> entityMetadata) {
      if (entityMetadata.getValue().isPresent()) {
         UUID uuid = entityMetadata.getValue().get();
         Entity entity;
         if (uuid.equals(this.session.getPlayerEntity().uuid())) {
            entity = this.session.getPlayerEntity();
         } else {
            entity = this.session.getEntityCache().getPlayerEntity(uuid);
         }

         if (entity == null) {
            this.ownerBedrockId = Long.MAX_VALUE;
         } else {
            this.ownerBedrockId = entity.geyserId();
         }
      } else {
         this.ownerBedrockId = 0L;
      }

      this.metadata.put(EntityDataTypes.OWNER_EID, this.ownerBedrockId);
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   @Generated
   public long getOwnerBedrockId() {
      return this.ownerBedrockId;
   }
}
