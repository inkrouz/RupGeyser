package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class OcelotEntity extends AnimalEntity {
   public OcelotEntity(EntitySpawnContext context) {
      super(context);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.OCELOT_FOOD;
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return !this.getFlag(EntityFlag.TRUSTING) && this.canEat(itemInHand) && this.session.getPlayerEntity().position().distanceSquared(this.position) < 9.0F
         ? InteractiveTag.FEED
         : super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return !this.getFlag(EntityFlag.TRUSTING) && this.canEat(itemInHand) && this.session.getPlayerEntity().position().distanceSquared(this.position) < 9.0F
         ? InteractionResult.SUCCESS
         : super.mobInteract(hand, itemInHand);
   }
}
