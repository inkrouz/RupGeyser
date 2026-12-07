package org.geysermc.geyser.entity.type.living.animal.horse;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;

public class ChestedHorseEntity extends AbstractHorseEntity {
   public ChestedHorseEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected int getContainerBaseSize() {
      return 16;
   }

   @Override
   protected boolean testSaddle(@NonNull GeyserItemStack itemInHand) {
      return false;
   }

   @Override
   protected boolean testForChest(@NonNull GeyserItemStack itemInHand) {
      return itemInHand.is(Items.CHEST) && !this.getFlag(EntityFlag.CHESTED);
   }

   @Override
   protected boolean additionalTestForInventoryOpen(@NonNull GeyserItemStack itemInHand) {
      return false;
   }
}
