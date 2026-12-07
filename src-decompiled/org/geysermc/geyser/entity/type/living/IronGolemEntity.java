package org.geysermc.geyser.entity.type.living;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class IronGolemEntity extends GolemEntity {
   public IronGolemEntity(EntitySpawnContext context) {
      super(context);
      this.setFlag(EntityFlag.BRIBED, true);
      this.metadata.put(EntityDataTypes.COLOR_2, (byte)0);
      this.maxHealth = 100.0F;
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (itemInHand.is(Items.IRON_INGOT)) {
         return this.health < this.maxHealth ? InteractionResult.SUCCESS : InteractionResult.PASS;
      } else {
         return super.mobInteract(hand, itemInHand);
      }
   }
}
