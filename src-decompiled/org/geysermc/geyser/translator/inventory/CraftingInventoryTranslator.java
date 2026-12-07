package org.geysermc.geyser.translator.inventory;

import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.inventory.SlotType;
import org.geysermc.geyser.inventory.updater.UIInventoryUpdater;
import org.geysermc.geyser.level.block.Blocks;

public class CraftingInventoryTranslator extends AbstractBlockInventoryTranslator<Container> {
   public CraftingInventoryTranslator() {
      super(10, Blocks.CRAFTING_TABLE, ContainerType.WORKBENCH, UIInventoryUpdater.INSTANCE);
   }

   @Override
   public int getGridSize() {
      return 9;
   }

   @Override
   public SlotType getSlotType(int javaSlot) {
      return javaSlot == 0 ? SlotType.OUTPUT : SlotType.NORMAL;
   }

   @Override
   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, Container container) {
      if (isCraftingGrid(slot)) {
         return new BedrockContainerSlot(ContainerSlotType.CRAFTING_INPUT, slot + 31);
      } else {
         return slot == 0 ? new BedrockContainerSlot(ContainerSlotType.CRAFTING_OUTPUT, 0) : super.javaSlotToBedrockContainer(slot, container);
      }
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      if (slotInfoData.getContainerName().getContainer() == ContainerSlotType.CRAFTING_INPUT) {
         return slotInfoData.getSlot() - 31;
      } else {
         return slotInfoData.getContainerName().getContainer() != ContainerSlotType.CRAFTING_OUTPUT
               && slotInfoData.getContainerName().getContainer() != ContainerSlotType.CREATED_OUTPUT
            ? super.bedrockSlotToJava(slotInfoData)
            : 0;
      }
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      if (slot < this.size) {
         return slot == 0 ? 50 : slot + 31;
      } else {
         return super.javaSlotToBedrock(slot);
      }
   }

   public static boolean isCraftingGrid(int slot) {
      return slot >= 1 && slot <= 9;
   }

   @Override
   public ContainerType closeContainerType(Container container) {
      return null;
   }
}
