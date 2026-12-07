package org.geysermc.geyser.translator.inventory.horse;

import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.inventory.updater.InventoryUpdater;
import org.geysermc.geyser.inventory.updater.MountInventoryUpdater;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.inventory.BaseInventoryTranslator;

public abstract class AbstractMountInventoryTranslator extends BaseInventoryTranslator<Container> {
   private final InventoryUpdater updater = MountInventoryUpdater.INSTANCE;

   public AbstractMountInventoryTranslator(int size) {
      super(size);
   }

   public boolean prepareInventory(GeyserSession session, Container container) {
      return true;
   }

   public void openInventory(GeyserSession session, Container container) {
   }

   public void closeInventory(GeyserSession session, Container container, boolean force) {
   }

   public void updateInventory(GeyserSession session, Container container) {
      this.updater.updateInventory(this, session, container);
   }

   public void updateSlot(GeyserSession session, Container container, int slot) {
      this.updater.updateSlot(this, session, container, slot);
   }
}
