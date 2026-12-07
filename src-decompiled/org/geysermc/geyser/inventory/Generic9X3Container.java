package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;

public class Generic9X3Container extends Container {
   private boolean isBarrel;

   public Generic9X3Container(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);
   }

   @Override
   public void setUsingRealBlock(boolean usingRealBlock, Block block) {
      super.setUsingRealBlock(usingRealBlock, block);
      if (usingRealBlock) {
         this.isBarrel = block == Blocks.BARREL;
      }
   }

   @Generated
   public boolean isBarrel() {
      return this.isBarrel;
   }

   @Generated
   public void setBarrel(final boolean isBarrel) {
      this.isBarrel = isBarrel;
   }
}
