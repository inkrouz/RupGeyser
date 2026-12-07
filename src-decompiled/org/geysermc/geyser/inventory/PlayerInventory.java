package org.geysermc.geyser.inventory;

import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.jetbrains.annotations.Range;

public class PlayerInventory extends Inventory {
   private int heldItemSlot;
   @NonNull
   private GeyserItemStack cursor = GeyserItemStack.EMPTY;

   public PlayerInventory(GeyserSession session) {
      super(session, 0, 46, null);
      this.heldItemSlot = 0;
   }

   @Override
   public int getOffsetForHotbar(@Range(from = 0L,to = 8L) int slot) {
      return slot + 36;
   }

   public void setCursor(@NonNull GeyserItemStack newCursor, GeyserSession session) {
      updateItemNetId(this.cursor, newCursor, session);
      this.cursor = newCursor;
   }

   public boolean isHolding(@NonNull Item item) {
      return this.getItemInHand().is(item) || this.getOffhand().is(item);
   }

   public GeyserItemStack getItemInHand(@NonNull Hand hand) {
      return hand == Hand.OFF_HAND ? this.getOffhand() : this.getItemInHand();
   }

   public GeyserItemStack getItemInHand() {
      if (36 + this.heldItemSlot > this.size) {
         GeyserImpl.getInstance().getLogger().debug("Held item slot was larger than expected!");
         return GeyserItemStack.EMPTY;
      } else {
         return this.items[36 + this.heldItemSlot];
      }
   }

   public Map<EquipmentSlot, GeyserItemStack> getEquipment() {
      return Map.of(
         EquipmentSlot.MAIN_HAND,
         this.getItemInHand(),
         EquipmentSlot.OFF_HAND,
         this.items[45],
         EquipmentSlot.BOOTS,
         this.items[8],
         EquipmentSlot.LEGGINGS,
         this.items[7],
         EquipmentSlot.CHESTPLATE,
         this.items[6],
         EquipmentSlot.HELMET,
         this.items[5]
      );
   }

   public void setItemInHand(@NonNull GeyserItemStack item) {
      if (36 + this.heldItemSlot > this.size) {
         GeyserImpl.getInstance().getLogger().debug("Held item slot was larger than expected!");
      } else {
         this.items[36 + this.heldItemSlot] = item;
      }
   }

   @Override
   public void setItem(int slot, @NonNull GeyserItemStack newItem, GeyserSession session) {
      PlayerEntity entity = session.getPlayerEntity();
      if (slot == this.getOffsetForHotbar(this.heldItemSlot) && entity.getFlag(EntityFlag.USING_ITEM) && newItem.is(Items.CROSSBOW)) {
         List<ItemStack> chargedProjectiles = newItem.getComponent(DataComponentTypes.CHARGED_PROJECTILES);
         if (chargedProjectiles != null && !chargedProjectiles.isEmpty()) {
            entity.setFlag(EntityFlag.USING_ITEM, false);
            entity.updateBedrockMetadata();
            session.releaseItem();
            session.setLastChargedProjectilesTime(System.currentTimeMillis());
         }
      }

      super.setItem(slot, newItem, session);
   }

   @Override
   public boolean shouldConfirmContainerClose() {
      return false;
   }

   public GeyserItemStack getOffhand() {
      return this.items[45];
   }

   @Generated
   public int getHeldItemSlot() {
      return this.heldItemSlot;
   }

   @Generated
   @NonNull
   public GeyserItemStack getCursor() {
      return this.cursor;
   }

   @Generated
   public void setHeldItemSlot(final int heldItemSlot) {
      this.heldItemSlot = heldItemSlot;
   }
}
