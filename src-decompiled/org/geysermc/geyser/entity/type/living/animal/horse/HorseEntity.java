package org.geysermc.geyser.entity.type.living.animal.horse;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class HorseEntity extends AbstractHorseEntity {
   public HorseEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setHorseVariant(IntEntityMetadata entityMetadata) {
      int value = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.VARIANT, value & 0xFF);
      this.metadata.put(EntityDataTypes.MARK_VARIANT, (value >> 8) % 5);
   }

   @Override
   protected boolean canUseSlot(EquipmentSlot slot) {
      return true;
   }
}
