package org.geysermc.geyser.translator.protocol.java.inventory;

import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.inventory.LecternContainer;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundContainerClosePacket;

@Translator(
   packet = ClientboundContainerClosePacket.class
)
public class JavaContainerCloseTranslator extends PacketTranslator<ClientboundContainerClosePacket> {
   public void translate(GeyserSession session, ClientboundContainerClosePacket packet) {
      InventoryHolder<? extends Inventory> holder = session.getInventoryHolder();
      boolean confirm = false;
      if (holder != null) {
         if (packet.getContainerId() == 0 && holder.inventory() instanceof LecternContainer container && container.isBookInPlayerInventory()) {
            InventoryUtils.closeInventory(session, holder, true);
            return;
         }

         confirm = holder.javaId() == packet.getContainerId();
      }

      InventoryUtils.closeInventory(session, packet.getContainerId(), confirm);
   }
}
