package org.geysermc.geyser.entity.type.living;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class TadpoleEntity extends AbstractFishEntity {
   public TadpoleEntity(EntitySpawnContext context) {
      super(context);
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.isFood(itemInHand) ? InteractiveTag.FEED : super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.isFood(itemInHand) ? InteractionResult.SUCCESS : super.mobInteract(hand, itemInHand);
   }

   private boolean isFood(GeyserItemStack itemStack) {
      return itemStack.is(this.session, ItemTag.FROG_FOOD);
   }
}
