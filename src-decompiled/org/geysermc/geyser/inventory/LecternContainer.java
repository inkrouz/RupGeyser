package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;

public class LecternContainer extends Container {
   private int currentBedrockPage = 0;
   private int maxPages = 50;
   private NbtMap blockEntityTag;
   private int currentBookHash;
   private boolean isBookInPlayerInventory = false;

   public LecternContainer(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);
   }

   public void setVirtualLecternBook(GeyserItemStack book, GeyserSession session) {
      this.isBookInPlayerInventory = true;
      super.setItem(0, book, session);
   }

   @Override
   public boolean shouldConfirmContainerClose() {
      return !this.isBookInPlayerInventory;
   }

   @Generated
   public int getCurrentBedrockPage() {
      return this.currentBedrockPage;
   }

   @Generated
   public int getMaxPages() {
      return this.maxPages;
   }

   @Generated
   public NbtMap getBlockEntityTag() {
      return this.blockEntityTag;
   }

   @Generated
   public int getCurrentBookHash() {
      return this.currentBookHash;
   }

   @Generated
   public boolean isBookInPlayerInventory() {
      return this.isBookInPlayerInventory;
   }

   @Generated
   public void setCurrentBedrockPage(final int currentBedrockPage) {
      this.currentBedrockPage = currentBedrockPage;
   }

   @Generated
   public void setMaxPages(final int maxPages) {
      this.maxPages = maxPages;
   }

   @Generated
   public void setBlockEntityTag(final NbtMap blockEntityTag) {
      this.blockEntityTag = blockEntityTag;
   }

   @Generated
   public void setCurrentBookHash(final int currentBookHash) {
      this.currentBookHash = currentBookHash;
   }
}
