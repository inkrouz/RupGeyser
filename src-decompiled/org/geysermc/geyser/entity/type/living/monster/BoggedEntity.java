package org.geysermc.geyser.entity.type.living.monster;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class BoggedEntity extends AbstractSkeletonEntity {
   private boolean sheared = false;

   public BoggedEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setSheared(BooleanEntityMetadata entityMetadata) {
      this.sheared = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.SHEARED, this.sheared);
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return itemInHand.is(Items.SHEARS) && this.readyForShearing() ? InteractiveTag.SHEAR : super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return itemInHand.is(Items.SHEARS) && this.readyForShearing() ? InteractionResult.SUCCESS : super.mobInteract(hand, itemInHand);
   }

   private boolean readyForShearing() {
      return !this.sheared && this.isAlive();
   }
}
