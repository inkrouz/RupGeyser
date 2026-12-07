package org.geysermc.geyser.entity.type;

import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class LeashKnotEntity extends Entity {
   public LeashKnotEntity(EntitySpawnContext context) {
      super(context.position(context.position().add(0.5F, 0.25F, 0.5F)));
   }

   @Override
   public InteractionResult interact(Hand hand) {
      return InteractionResult.SUCCESS;
   }
}
