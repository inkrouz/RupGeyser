package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.FilterTextPacket;
import org.geysermc.geyser.inventory.AnvilContainer;
import org.geysermc.geyser.inventory.CartographyContainer;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;

@Translator(
   packet = FilterTextPacket.class
)
public class BedrockFilterTextTranslator extends PacketTranslator<FilterTextPacket> {
   public void translate(GeyserSession session, FilterTextPacket packet) {
      InventoryHolder<?> holder = session.getInventoryHolder();
      if (holder != null) {
         if (holder.inventory() instanceof CartographyContainer) {
            return;
         }

         if (holder.inventory() instanceof AnvilContainer anvilContainer) {
            packet.setText(anvilContainer.checkForRename(session, packet.getText()));
            holder.updateSlot(1);
         }
      }

      packet.setFromServer(true);
      session.sendUpstreamPacket(packet);
   }
}
