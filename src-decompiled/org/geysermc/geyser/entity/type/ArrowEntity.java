package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class ArrowEntity extends AbstractArrowEntity {
   public ArrowEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setPotionEffectColor(IntEntityMetadata entityMetadata) {
      int potionColor = entityMetadata.getPrimitiveValue();
      if (potionColor == -1) {
         this.metadata.put(EntityDataTypes.CUSTOM_DISPLAY, (byte)0);
      } else {
         this.metadata.put(EntityDataTypes.CUSTOM_DISPLAY, Potion.toTippedArrowId(potionColor & 16777215));
      }
   }
}
