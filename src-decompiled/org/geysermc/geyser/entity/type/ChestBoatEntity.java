package org.geysermc.geyser.entity.type;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class ChestBoatEntity extends BoatEntity {
   public ChestBoatEntity(EntitySpawnContext context, BoatEntity.BoatVariant variant) {
      super(context, variant);
   }

   @Override
   protected InteractiveTag testInteraction(Hand hand) {
      return this.passengers.isEmpty() && !this.session.isSneaking() ? super.testInteraction(hand) : InteractiveTag.OPEN_CONTAINER;
   }

   @Override
   public InteractionResult interact(Hand hand) {
      return this.passengers.isEmpty() && !this.session.isSneaking() ? super.interact(hand) : InteractionResult.SUCCESS;
   }
}
