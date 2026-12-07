package org.geysermc.geyser.translator.inventory.furnace;

import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.packet.ContainerSetDataPacket;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.inventory.SlotType;
import org.geysermc.geyser.inventory.updater.ContainerInventoryUpdater;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.inventory.AbstractBlockInventoryTranslator;

public abstract class AbstractFurnaceInventoryTranslator extends AbstractBlockInventoryTranslator<Container> {
   AbstractFurnaceInventoryTranslator(Block javaBlock, ContainerType containerType) {
      super(3, javaBlock.defaultBlockState().withValue(Properties.LIT, false), containerType, ContainerInventoryUpdater.INSTANCE);
   }

   @Override
   public void updateProperty(GeyserSession session, Container container, int key, int value) {
      ContainerSetDataPacket dataPacket = new ContainerSetDataPacket();
      dataPacket.setWindowId((byte)container.getBedrockId());
      switch (key) {
         case 0:
            dataPacket.setProperty(1);
            break;
         case 1:
            dataPacket.setProperty(2);
            break;
         case 2:
            dataPacket.setProperty(0);
            break;
         default:
            return;
      }

      dataPacket.setValue(value);
      session.sendUpstreamPacket(dataPacket);
   }

   @Override
   public SlotType getSlotType(int javaSlot) {
      return javaSlot == 2 ? SlotType.FURNACE_OUTPUT : SlotType.NORMAL;
   }

   @Override
   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, Container container) {
      if (slot == 1) {
         return new BedrockContainerSlot(ContainerSlotType.FURNACE_FUEL, this.javaSlotToBedrock(slot));
      } else {
         return slot == 2
            ? new BedrockContainerSlot(ContainerSlotType.FURNACE_RESULT, this.javaSlotToBedrock(slot))
            : super.javaSlotToBedrockContainer(slot, container);
      }
   }
}
