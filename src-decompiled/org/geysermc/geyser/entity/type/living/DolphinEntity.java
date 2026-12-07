package org.geysermc.geyser.entity.type.living;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class DolphinEntity extends AgeableWaterEntity {
   public DolphinEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   @Override
   protected float getBabySize() {
      return 0.65F;
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return !itemInHand.isEmpty() && itemInHand.is(this.session, ItemTag.FISHES) ? InteractiveTag.FEED : super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return !itemInHand.isEmpty() && itemInHand.is(this.session, ItemTag.FISHES) ? InteractionResult.SUCCESS : super.mobInteract(hand, itemInHand);
   }
}
