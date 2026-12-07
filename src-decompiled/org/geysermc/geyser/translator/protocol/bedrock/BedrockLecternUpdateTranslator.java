package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.LecternUpdatePacket;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.inventory.LecternContainer;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerButtonClickPacket;

@Translator(
   packet = LecternUpdatePacket.class
)
public class BedrockLecternUpdateTranslator extends PacketTranslator<LecternUpdatePacket> {
   public void translate(GeyserSession session, LecternUpdatePacket packet) {
      InventoryHolder<?> holder = session.getInventoryHolder();
      if (holder != null && holder.inventory() instanceof LecternContainer lecternContainer) {
         int var12 = lecternContainer.getCurrentBedrockPage();
         int requestedPage = packet.getPage();
         int page = MathUtils.constrain(MathUtils.constrain(requestedPage, var12 - 1, var12 + 1), 0, lecternContainer.getMaxPages());
         if (var12 == requestedPage) {
            InventoryUtils.sendJavaContainerClose((InventoryHolder<? extends Inventory>)holder);
            InventoryUtils.closeInventory(session, holder, false);
         } else if (var12 != page) {
            int newJavaPage = page * 2;
            int currentJavaPage = var12 * 2;
            if (!lecternContainer.isUsingRealBlock()) {
               holder.updateProperty(0, newJavaPage);
               return;
            }

            if (newJavaPage > currentJavaPage) {
               for (int i = currentJavaPage; i < newJavaPage; i++) {
                  ServerboundContainerButtonClickPacket clickButtonPacket = new ServerboundContainerButtonClickPacket(lecternContainer.getJavaId(), 2);
                  session.sendDownstreamGamePacket(clickButtonPacket);
               }
            } else {
               for (int i = currentJavaPage; i > newJavaPage; i--) {
                  ServerboundContainerButtonClickPacket clickButtonPacket = new ServerboundContainerButtonClickPacket(lecternContainer.getJavaId(), 1);
                  session.sendDownstreamGamePacket(clickButtonPacket);
               }
            }
         }
      } else {
         session.getGeyser().getLogger().debug("Expected lectern but it wasn't open!");
      }
   }
}
