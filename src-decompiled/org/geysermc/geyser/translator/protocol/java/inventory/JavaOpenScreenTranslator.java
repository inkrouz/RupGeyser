package org.geysermc.geyser.translator.protocol.java.inventory;

import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.inventory.InventoryTranslator;
import org.geysermc.geyser.translator.inventory.OldSmithingTableTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundOpenScreenPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerClosePacket;

@Translator(
   packet = ClientboundOpenScreenPacket.class
)
public class JavaOpenScreenTranslator extends PacketTranslator<ClientboundOpenScreenPacket> {
   private static final Component SMITHING_TABLE_COMPONENT = Component.translatable("container.upgrade");

   public void translate(GeyserSession session, ClientboundOpenScreenPacket packet) {
      GeyserImpl.getInstance().getLogger().debug(session, packet.toString());
      if (packet.getContainerId() != 0) {
         InventoryHolder<? extends Inventory> currentInventory = session.getInventoryHolder();
         InventoryTranslator<? extends Inventory> newTranslator;
         if (session.isOldSmithingTable() && packet.getType() == ContainerType.ANVIL && packet.getTitle().equals(SMITHING_TABLE_COMPONENT)) {
            newTranslator = OldSmithingTableTranslator.INSTANCE;
         } else {
            newTranslator = InventoryTranslator.inventoryTranslator(packet.getType());
         }

         if (session.hasFormOpen()) {
            session.closeForm();
         }

         if (newTranslator == null) {
            if (currentInventory != null) {
               InventoryUtils.closeInventory(session, currentInventory, true);
            }

            ServerboundContainerClosePacket closeWindowPacket = new ServerboundContainerClosePacket(packet.getContainerId());
            session.sendDownstreamGamePacket(closeWindowPacket);
         } else {
            String name = MessageTranslator.convertMessage(packet.getTitle(), session.locale());
            Inventory newInventory = newTranslator.createInventory(session, name, packet.getContainerId(), packet.getType());
            InventoryHolder<? extends Inventory> newInventoryHolder = new InventoryHolder<>(session, newInventory, newTranslator);
            if (currentInventory != null) {
               if (newTranslator.canReuseInventory(session, newInventory, currentInventory.inventory())) {
                  newInventoryHolder.inheritFromExisting(currentInventory);
                  GeyserImpl.getInstance().getLogger().debug(session, "Able to reuse current inventory. Is current pending? %s", currentInventory.pending());
                  if (newInventory.isDisplayed()) {
                     newInventoryHolder.updateInventory();
                  }

                  return;
               }

               InventoryUtils.closeInventory(session, currentInventory, true);
            }

            InventoryUtils.openInventory(newInventoryHolder);
         }
      }
   }
}
