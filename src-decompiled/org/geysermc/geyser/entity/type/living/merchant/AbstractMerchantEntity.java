package org.geysermc.geyser.entity.type.living.merchant;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.AgeableEntity;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class AbstractMerchantEntity extends AgeableEntity {
   public AbstractMerchantEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return !itemInHand.is(Items.VILLAGER_SPAWN_EGG)
            && (this.javaDefinition != VanillaEntities.VILLAGER || !this.getFlag(EntityFlag.SLEEPING) && ((VillagerEntity)this).isCanTradeWith())
            && !this.isBaby()
         ? InteractiveTag.TRADE
         : super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return itemInHand.is(Items.VILLAGER_SPAWN_EGG)
            || this.javaDefinition == VanillaEntities.VILLAGER && this.getFlag(EntityFlag.SLEEPING)
            || this.javaDefinition == VanillaEntities.WANDERING_TRADER && this.getFlag(EntityFlag.BABY)
         ? super.mobInteract(hand, itemInHand)
         : InteractionResult.SUCCESS;
   }
}
