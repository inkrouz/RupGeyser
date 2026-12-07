package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.ItemStackRequestPacket;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;

@Translator(
   packet = ItemStackRequestPacket.class
)
public class BedrockItemStackRequestTranslator extends PacketTranslator<ItemStackRequestPacket> {
   public void translate(GeyserSession session, ItemStackRequestPacket packet) {
      InventoryHolder<?> holder = session.getInventoryHolder();
      if (holder != null) {
         holder.translateRequests(packet.getRequests());
      }
   }
}
