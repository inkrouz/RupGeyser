package org.geysermc.geyser.translator.protocol.java.inventory;

import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundContainerSetDataPacket;

@Translator(
   packet = ClientboundContainerSetDataPacket.class
)
public class JavaContainerSetDataTranslator extends PacketTranslator<ClientboundContainerSetDataPacket> {
   public void translate(GeyserSession session, ClientboundContainerSetDataPacket packet) {
      InventoryHolder<?> inventory = InventoryUtils.getInventory(session, packet.getContainerId());
      if (inventory != null) {
         inventory.updateProperty(packet.getRawProperty(), packet.getValue());
      }
   }
}
