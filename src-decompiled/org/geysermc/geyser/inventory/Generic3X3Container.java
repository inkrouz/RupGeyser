package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;

public class Generic3X3Container extends Container {
   private boolean isDropper = false;

   public Generic3X3Container(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);
   }

   @Override
   public void setUsingRealBlock(boolean usingRealBlock, Block block) {
      super.setUsingRealBlock(usingRealBlock, block);
      if (usingRealBlock) {
         this.isDropper = block == Blocks.DROPPER;
      }
   }

   @Generated
   public boolean isDropper() {
      return this.isDropper;
   }
}
