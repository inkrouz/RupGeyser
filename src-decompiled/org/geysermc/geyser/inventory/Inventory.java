package org.geysermc.geyser.inventory;

import java.util.Arrays;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.LodestoneTracker;
import org.jetbrains.annotations.Range;

public abstract class Inventory {
   protected final int javaId;
   private int bedrockId;
   private int stateId;
   private int nextStateId = -1;
   protected final int size;
   @Nullable
   protected final ContainerType containerType;
   protected final String title;
   protected final GeyserItemStack[] items;
   protected Vector3i holderPosition = Vector3i.ZERO;
   protected long holderId = -1L;
   private boolean displayed;

   protected Inventory(GeyserSession session, int id, int size, @Nullable ContainerType containerType) {
      this(session, "Inventory", id, size, containerType);
   }

   protected Inventory(GeyserSession session, String title, int javaId, int size, @Nullable ContainerType containerType) {
      this.javaId = javaId;
      this.size = size;
      this.containerType = containerType;
      this.title = this.getPrefixedTitle(session, title);
      this.items = new GeyserItemStack[size];
      Arrays.fill(this.items, GeyserItemStack.EMPTY);
      this.bedrockId = javaId <= 100 ? javaId : javaId % 100 + 1;
      if (session.getInventoryHolder() != null && session.getInventoryHolder().bedrockId() == this.bedrockId || session.isClosingInventory()) {
         this.bedrockId++;
      }
   }

   public GeyserItemStack getItem(int slot) {
      if (slot > this.size) {
         GeyserImpl.getInstance().getLogger().debug("Tried to get an item out of bounds! " + this);
         return GeyserItemStack.EMPTY;
      } else {
         return this.items[slot];
      }
   }

   public abstract int getOffsetForHotbar(@Range(from = 0L,to = 8L) int slot);

   public void setItem(int slot, @NonNull GeyserItemStack newItem, GeyserSession session) {
      if (slot >= 0 && slot < this.size) {
         GeyserItemStack oldItem = this.items[slot];
         updateItemNetId(oldItem, newItem, session);
         this.items[slot] = newItem;
         if (newItem.is(Items.COMPASS)) {
            LodestoneTracker tracker = newItem.getComponent(DataComponentTypes.LODESTONE_TRACKER);
            if (tracker != null) {
               session.getLodestoneCache().cacheInventoryItem(newItem, tracker);
            }
         }
      } else {
         session.getGeyser().getLogger().debug("Tried to set an item out of bounds (slot was " + slot + ")! " + this);
      }
   }

   public static void updateItemNetId(GeyserItemStack oldItem, GeyserItemStack newItem, GeyserSession session) {
      if (!newItem.isEmpty()) {
         ItemDefinition oldMapping = ItemTranslator.getBedrockItemDefinition(session, oldItem);
         ItemDefinition newMapping = ItemTranslator.getBedrockItemDefinition(session, newItem);
         if (oldMapping.equals(newMapping)) {
            newItem.setNetId(oldItem.getNetId());
            newItem.mergeBundleData(session, oldItem.getBundleData());
         } else {
            newItem.setNetId(session.getNextItemNetId());
            session.getBundleCache().markNewBundle(newItem.getBundleData());
            session.getBundleCache().onOldItemDelete(oldItem);
         }
      } else {
         session.getBundleCache().onOldItemDelete(oldItem);
      }
   }

   public void incrementStateId(int count) {
      this.nextStateId = (this.nextStateId == -1 ? this.stateId : this.nextStateId) + count & 32767;
   }

   public void resetNextStateId() {
      this.nextStateId = -1;
   }

   public boolean shouldConfirmContainerClose() {
      return true;
   }

   protected String getPrefixedTitle(GeyserSession session, String title) {
      return title;
   }

   @Generated
   @Override
   public String toString() {
      return "Inventory(javaId="
         + this.getJavaId()
         + ", bedrockId="
         + this.getBedrockId()
         + ", stateId="
         + this.getStateId()
         + ", nextStateId="
         + this.getNextStateId()
         + ", size="
         + this.getSize()
         + ", containerType="
         + this.getContainerType()
         + ", title="
         + this.getTitle()
         + ", items="
         + Arrays.deepToString(this.items)
         + ", holderPosition="
         + this.getHolderPosition()
         + ", holderId="
         + this.getHolderId()
         + ", displayed="
         + this.isDisplayed()
         + ")";
   }

   @Generated
   public int getJavaId() {
      return this.javaId;
   }

   @Generated
   public void setBedrockId(final int bedrockId) {
      this.bedrockId = bedrockId;
   }

   @Generated
   public int getBedrockId() {
      return this.bedrockId;
   }

   @Generated
   public int getStateId() {
      return this.stateId;
   }

   @Generated
   public void setStateId(final int stateId) {
      this.stateId = stateId;
   }

   @Generated
   public int getNextStateId() {
      return this.nextStateId;
   }

   @Generated
   public int getSize() {
      return this.size;
   }

   @Generated
   @Nullable
   public ContainerType getContainerType() {
      return this.containerType;
   }

   @Generated
   public String getTitle() {
      return this.title;
   }

   @Generated
   public Vector3i getHolderPosition() {
      return this.holderPosition;
   }

   @Generated
   public void setHolderPosition(final Vector3i holderPosition) {
      this.holderPosition = holderPosition;
   }

   @Generated
   public long getHolderId() {
      return this.holderId;
   }

   @Generated
   public void setHolderId(final long holderId) {
      this.holderId = holderId;
   }

   @Generated
   public boolean isDisplayed() {
      return this.displayed;
   }

   @Generated
   public void setDisplayed(final boolean displayed) {
      this.displayed = displayed;
   }
}
