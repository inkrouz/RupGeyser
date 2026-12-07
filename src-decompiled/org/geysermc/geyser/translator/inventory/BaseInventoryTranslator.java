package org.geysermc.geyser.translator.inventory;

import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.inventory.SlotType;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;

public abstract class BaseInventoryTranslator<Type extends Container> extends InventoryTranslator<Type> {
   public BaseInventoryTranslator(int size) {
      super(size);
   }

   public void updateProperty(GeyserSession session, Type container, int key, int value) {
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      int slotnum = slotInfoData.getSlot();
      switch (slotInfoData.getContainerName().getContainer()) {
         case HOTBAR_AND_INVENTORY:
         case HOTBAR:
         case INVENTORY:
            if (slotnum >= 9) {
               return slotnum + this.size - 9;
            }

            return slotnum + this.size + 27;
         default:
            return slotnum;
      }
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      if (slot >= this.size) {
         int tmp = slot - this.size;
         return tmp < 27 ? tmp + 9 : tmp - 27;
      } else {
         return slot;
      }
   }

   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, Type inventory) {
      if (slot >= this.size) {
         int tmp = slot - this.size;
         return tmp < 27 ? new BedrockContainerSlot(ContainerSlotType.INVENTORY, tmp + 9) : new BedrockContainerSlot(ContainerSlotType.HOTBAR, tmp - 27);
      } else {
         throw new IllegalArgumentException("Unknown bedrock slot");
      }
   }

   @Override
   public SlotType getSlotType(int javaSlot) {
      return SlotType.NORMAL;
   }

   public Type createInventory(GeyserSession session, String name, int windowId, ContainerType containerType) {
      return (Type)(new Container(session, name, windowId, this.size, containerType));
   }
}
