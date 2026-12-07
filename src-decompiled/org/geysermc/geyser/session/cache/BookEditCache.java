package org.geysermc.geyser.session.cache;

import lombok.Generated;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundEditBookPacket;

public class BookEditCache {
   private final GeyserSession session;
   private ServerboundEditBookPacket packet;
   private long lastBookUpdate;

   public BookEditCache(GeyserSession session) {
      this.session = session;
   }

   public void checkForSend() {
      if (this.packet != null) {
         if (System.currentTimeMillis() - this.lastBookUpdate >= 1000L) {
            GeyserItemStack itemStack = this.session.getPlayerInventory().getItemInHand();
            if (itemStack != null && itemStack.is(Items.WRITABLE_BOOK)) {
               this.session.sendDownstreamGamePacket(this.packet);
               this.packet = null;
               this.lastBookUpdate = System.currentTimeMillis();
            } else {
               this.packet = null;
            }
         }
      }
   }

   @Generated
   public void setPacket(final ServerboundEditBookPacket packet) {
      this.packet = packet;
   }
}
