package org.geysermc.geyser.entity.type.living.animal.horse;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class SkeletonHorseEntity extends AbstractHorseEntity {
   public SkeletonHorseEntity(EntitySpawnContext context) {
      super(context);
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.testUndeadHorseInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.undeadHorseInteract(hand, itemInHand);
   }
}
