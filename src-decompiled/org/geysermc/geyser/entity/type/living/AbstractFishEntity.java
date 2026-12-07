package org.geysermc.geyser.entity.type.living;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class AbstractFishEntity extends WaterEntity {
   public AbstractFishEntity(EntitySpawnContext context) {
      super(context);
      this.setFlag(EntityFlag.CAN_SWIM, true);
      this.setFlag(EntityFlag.BREATHING, true);
      this.setFlag(EntityFlag.CAN_CLIMB, false);
      this.setFlag(EntityFlag.HAS_GRAVITY, false);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return EntityUtils.attemptToBucket(itemInHand) ? InteractionResult.SUCCESS : super.mobInteract(hand, itemInHand);
   }
}
