package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.jetbrains.annotations.Range;

public class CrafterContainer extends Container {
   private GeyserItemStack resultItem = GeyserItemStack.EMPTY;
   private boolean triggered = false;
   private short disabledSlotsMask = 0;

   public CrafterContainer(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);
   }

   @Override
   public GeyserItemStack getItem(int slot) {
      if (slot == 45) {
         return this.resultItem;
      } else {
         return isCraftingGrid(slot) ? super.getItem(slot) : this.playerInventory.getItem(slot - 9 + 9);
      }
   }

   @Override
   public int getOffsetForHotbar(@Range(from = 0L,to = 8L) int slot) {
      return this.playerInventory.getOffsetForHotbar(slot) - 9 + 9;
   }

   @Override
   public void setItem(int slot, @NonNull GeyserItemStack newItem, GeyserSession session) {
      if (slot == 45) {
         this.resultItem = newItem;
      } else if (isCraftingGrid(slot)) {
         super.setItem(slot, newItem, session);
      } else {
         this.playerInventory.setItem(slot - 9 + 9, newItem, session);
      }
   }

   public void setSlot(int slot, boolean enabled) {
      if (!isCraftingGrid(slot)) {
         GeyserImpl.getInstance().getLogger().warning("Crafter slot out of bounds: " + slot);
      } else {
         if (enabled) {
            this.disabledSlotsMask = (short)(this.disabledSlotsMask & ~(1 << slot));
         } else {
            this.disabledSlotsMask = (short)(this.disabledSlotsMask | 1 << slot);
         }
      }
   }

   private static boolean isCraftingGrid(int slot) {
      return slot >= 0 && slot <= 8;
   }

   @Generated
   public GeyserItemStack getResultItem() {
      return this.resultItem;
   }

   @Generated
   public boolean isTriggered() {
      return this.triggered;
   }

   @Generated
   public short getDisabledSlotsMask() {
      return this.disabledSlotsMask;
   }

   @Generated
   public void setTriggered(final boolean triggered) {
      this.triggered = triggered;
   }
}
