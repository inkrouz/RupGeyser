package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.AgeableEntity;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public abstract class AnimalEntity extends AgeableEntity {
   public AnimalEntity(EntitySpawnContext context) {
      super(context);
   }

   protected final boolean canEat(GeyserItemStack itemStack) {
      Tag<Item> tag = this.getFoodTag();
      return tag == null ? false : itemStack.is(this.session, tag);
   }

   @Nullable
   protected abstract Tag<Item> getFoodTag();

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.canEat(itemInHand) ? InteractiveTag.FEED : super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (this.canEat(itemInHand)) {
         if (this.getFlag(EntityFlag.BABY)) {
            this.playEntityEvent(EntityEventType.BABY_ANIMAL_FEED);
            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.CONSUME;
         }
      } else {
         return super.mobInteract(hand, itemInHand);
      }
   }
}
