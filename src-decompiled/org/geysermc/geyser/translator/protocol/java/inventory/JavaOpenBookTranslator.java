package org.geysermc.geyser.translator.protocol.java.inventory;

import java.util.Objects;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.inventory.LecternContainer;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.inventory.InventoryTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundOpenBookPacket;

@Translator(
   packet = ClientboundOpenBookPacket.class
)
public class JavaOpenBookTranslator extends PacketTranslator<ClientboundOpenBookPacket> {
   private static final int FAKE_LECTERN_WINDOW_ID = -69;

   public void translate(GeyserSession session, ClientboundOpenBookPacket packet) {
      GeyserItemStack stack = session.getPlayerInventory().getItemInHand();
      if (stack.getItemData(session).equals(session.getCurrentBook())) {
         session.setCurrentBook(null);
      } else {
         if (stack.getComponent(DataComponentTypes.WRITABLE_BOOK_CONTENT) != null || stack.getComponent(DataComponentTypes.WRITTEN_BOOK_CONTENT) != null) {
            InventoryHolder<?> openInventory = session.getInventoryHolder();
            if (openInventory != null) {
               InventoryUtils.sendJavaContainerClose((InventoryHolder<? extends Inventory>)openInventory);
               InventoryUtils.closeInventory(session, openInventory, true);
            }

            if (session.hasFormOpen()) {
               session.closeForm();
            }

            InventoryTranslator<LecternContainer> translator = InventoryTranslator.inventoryTranslator(ContainerType.LECTERN);
            Objects.requireNonNull(translator, "could not find lectern inventory translator!");
            LecternContainer container = translator.createInventory(session, "", -69, ContainerType.LECTERN);
            container.setVirtualLecternBook(stack, session);
            InventoryUtils.openInventory(new InventoryHolder(session, container, translator));
         }
      }
   }
}
