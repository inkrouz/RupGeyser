package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;

public class StonecutterContainer extends Container {
   private int stonecutterButton = -1;

   public StonecutterContainer(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);
   }

   @Override
   public void setItem(int slot, @NonNull GeyserItemStack newItem, GeyserSession session) {
      if (slot == 0 && !newItem.isSameItem(this.items[slot])) {
         this.stonecutterButton = -1;
      }

      super.setItem(slot, newItem, session);
   }

   @Generated
   public void setStonecutterButton(final int stonecutterButton) {
      this.stonecutterButton = stonecutterButton;
   }

   @Generated
   public int getStonecutterButton() {
      return this.stonecutterButton;
   }
}
