package org.geysermc.geyser.entity.type.living;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Leashable;
import org.geysermc.geyser.entity.type.LivingEntity;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.enchantment.EnchantmentComponent;
import org.geysermc.geyser.item.type.SpawnEggItem;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.geyser.util.ItemUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Equippable;

public class MobEntity extends LivingEntity implements Leashable {
   private long leashHolderBedrockId;

   public MobEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setLeashHolderBedrockId(-1L);
   }

   public void setMobFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.NO_AI, (xd & 1) == 1);
   }

   @Override
   public void setLeashHolderBedrockId(long bedrockId) {
      this.leashHolderBedrockId = bedrockId;
      this.metadata.put(EntityDataTypes.LEASH_HOLDER, bedrockId);
   }

   @Override
   protected final InteractiveTag testInteraction(Hand hand) {
      if (!this.isAlive()) {
         return InteractiveTag.NONE;
      } else if (this.leashHolderBedrockId == this.session.getPlayerEntity().geyserId()) {
         return InteractiveTag.REMOVE_LEASH;
      } else {
         GeyserItemStack itemStack = this.session.getPlayerInventory().getItemInHand(hand);
         if (itemStack.is(Items.NAME_TAG)) {
            InteractionResult result = this.checkInteractWithNameTag(itemStack);
            if (result.consumesAction()) {
               return InteractiveTag.NAME;
            }
         }

         InteractiveTag tag = this.testMobInteraction(hand, itemStack);
         return tag != InteractiveTag.NONE ? tag : super.testInteraction(hand);
      }
   }

   @Override
   public final InteractionResult interact(Hand hand) {
      if (!this.isAlive()) {
         return InteractionResult.PASS;
      } else {
         GeyserItemStack itemInHand = this.session.getPlayerInventory().getItemInHand(hand);
         InteractionResult result = this.checkPriorityInteractions(itemInHand);
         if (result.consumesAction()) {
            return result;
         } else {
            InteractionResult mobResult = this.mobInteract(hand, itemInHand);
            return mobResult.consumesAction() ? mobResult : super.interact(hand);
         }
      }
   }

   public boolean canShearEquipment() {
      if (!this.passengers.isEmpty()) {
         return false;
      } else {
         for (EquipmentSlot slot : EquipmentSlot.values()) {
            GeyserItemStack equipped = this.getItemInSlot(slot);
            if (!equipped.isEmpty()) {
               Equippable equippable = equipped.getComponent(DataComponentTypes.EQUIPPABLE);
               if (equippable != null
                  && equippable.canBeSheared()
                  && (
                     !ItemUtils.hasEffect(this.session, equipped, EnchantmentComponent.PREVENT_ARMOR_CHANGE) || this.session.getGameMode() == GameMode.CREATIVE
                  )) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private InteractionResult checkPriorityInteractions(GeyserItemStack itemInHand) {
      if (itemInHand.is(Items.NAME_TAG)) {
         InteractionResult result = this.checkInteractWithNameTag(itemInHand);
         if (result.consumesAction()) {
            return result;
         }
      } else if (itemInHand.asItem() instanceof SpawnEggItem) {
         return InteractionResult.CONSUME;
      }

      return InteractionResult.PASS;
   }

   @NonNull
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return InteractiveTag.NONE;
   }

   @NonNull
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return InteractionResult.PASS;
   }

   @Override
   public boolean canBeLeashed() {
      return !this.isEnemy();
   }

   @Override
   public long leashHolderBedrockId() {
      return this.leashHolderBedrockId;
   }

   protected boolean isEnemy() {
      return false;
   }
}
