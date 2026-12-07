package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.jetbrains.annotations.Range;

public class Container extends Inventory {
   protected final PlayerInventory playerInventory;
   private final int containerSize;
   private boolean isUsingRealBlock = false;

   public Container(GeyserSession session, String title, int id, int size, @Nullable ContainerType containerType) {
      super(session, title, id, size, containerType);
      this.playerInventory = session.getPlayerInventory();
      this.containerSize = this.size + 36;
   }

   @Override
   public GeyserItemStack getItem(int slot) {
      return slot < this.size ? super.getItem(slot) : this.playerInventory.getItem(slot - this.size + 9);
   }

   @Override
   public int getOffsetForHotbar(@Range(from = 0L,to = 8L) int slot) {
      return this.playerInventory.getOffsetForHotbar(slot) - 9 + this.size;
   }

   @Override
   public void setItem(int slot, @NonNull GeyserItemStack newItem, GeyserSession session) {
      if (slot < this.size) {
         super.setItem(slot, newItem, session);
      } else {
         this.playerInventory.setItem(slot - this.size + 9, newItem, session);
      }
   }

   @Override
   public int getSize() {
      return this.containerSize;
   }

   public void setUsingRealBlock(boolean usingRealBlock, Block block) {
      this.isUsingRealBlock = usingRealBlock;
   }

   @Override
   protected String getPrefixedTitle(GeyserSession session, String title) {
      return session.integratedPackActive() ? getIntegratedPackTitlePrefix(this.containerType) + title : title;
   }

   public static String getIntegratedPackTitlePrefix(@Nullable ContainerType containerType) {
      if (containerType == null) {
         return "";
      } else {
         return switch (containerType) {
            case GENERIC_9X1 -> "§z§1§r";
            case GENERIC_9X2 -> "§z§2§r";
            case GENERIC_9X3 -> "§z§3§r";
            case GENERIC_9X4 -> "§z§4§r";
            case GENERIC_9X5 -> "§z§5§r";
            case GENERIC_9X6 -> "§z§6§r";
            default -> "";
         };
      }
   }

   @Generated
   public PlayerInventory getPlayerInventory() {
      return this.playerInventory;
   }

   @Generated
   public int getContainerSize() {
      return this.containerSize;
   }

   @Generated
   public boolean isUsingRealBlock() {
      return this.isUsingRealBlock;
   }
}
