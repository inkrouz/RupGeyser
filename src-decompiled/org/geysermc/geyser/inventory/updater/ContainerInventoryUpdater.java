package org.geysermc.geyser.inventory.updater;

import java.util.Arrays;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.inventory.InventoryTranslator;

public class ContainerInventoryUpdater extends InventoryUpdater {
   public static final ContainerInventoryUpdater INSTANCE = new ContainerInventoryUpdater();

   @Override
   public void updateInventory(InventoryTranslator<?> translator, GeyserSession session, Inventory inventory) {
      super.updateInventory(translator, session, inventory);
      ItemData[] bedrockItems = new ItemData[translator.size];

      for (int i = 0; i < bedrockItems.length; i++) {
         bedrockItems[translator.javaSlotToBedrock(i)] = inventory.getItem(i).getItemData(session);
      }

      InventoryContentPacket contentPacket = new InventoryContentPacket();
      contentPacket.setContainerId(inventory.getBedrockId());
      contentPacket.setContents(Arrays.asList(bedrockItems));
      session.sendUpstreamPacket(contentPacket);
   }

   @Override
   public boolean updateSlot(InventoryTranslator<?> translator, GeyserSession session, Inventory inventory, int javaSlot) {
      if (super.updateSlot(translator, session, inventory, javaSlot)) {
         return true;
      } else {
         InventorySlotPacket slotPacket = new InventorySlotPacket();
         slotPacket.setContainerId(inventory.getBedrockId());
         slotPacket.setSlot(translator.javaSlotToBedrock(javaSlot));
         slotPacket.setItem(inventory.getItem(javaSlot).getItemData(session));
         session.sendUpstreamPacket(slotPacket);
         return true;
      }
   }
}
