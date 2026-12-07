package org.geysermc.geyser.translator.protocol.bedrock;

import java.util.concurrent.TimeUnit;
import org.cloudburstmc.protocol.bedrock.packet.ContainerClosePacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.inventory.MerchantInventoryTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;

@Translator(
   packet = ContainerClosePacket.class
)
public class BedrockContainerCloseTranslator extends PacketTranslator<ContainerClosePacket> {
   public void translate(GeyserSession session, ContainerClosePacket packet) {
      GeyserImpl.getInstance().getLogger().debug(session, packet.toString());
      byte bedrockId = packet.getId();
      session.sendUpstreamPacket(packet);
      session.setClosingInventory(false);
      InventoryHolder<? extends Inventory> holder = session.getInventoryHolder();
      if (bedrockId == -1 && holder != null) {
         if (holder.translator() instanceof MerchantInventoryTranslator) {
            bedrockId = (byte)holder.bedrockId();
         } else if (holder.bedrockId() == session.getPendingOrCurrentBedrockInventoryId()) {
            holder.inventory().setDisplayed(false);
            if (holder.containerOpenAttempts() < 7) {
               holder.incrementContainerOpenAttempts();
               holder.pending(true);
               session.scheduleInEventLoop(() -> {
                  InventoryUtils.scheduleInventoryOpen(session);
                  GeyserImpl.getInstance().getLogger().debug(session, "Unable to open a virtual inventory, sent another latency packet!");
               }, 150L, TimeUnit.MILLISECONDS);
               return;
            }

            GeyserImpl.getInstance().getLogger().warning(session.bedrockUsername() + " exceeded 7 attempts to open a virtual inventory!");
            GeyserImpl.getInstance().getLogger().debug(session, packet + " " + holder.inventory().getClass().getSimpleName());
            bedrockId = (byte)holder.bedrockId();
         }
      }

      session.setPendingOrCurrentBedrockInventoryId(-1);
      if (holder != null) {
         if (bedrockId == holder.bedrockId()) {
            InventoryUtils.sendJavaContainerClose(holder);
            InventoryUtils.closeInventory(session, holder, false);
            return;
         }

         InventoryUtils.openPendingInventory(session);
      } else {
         session.getFormCache().resendAllForms();
      }
   }
}
