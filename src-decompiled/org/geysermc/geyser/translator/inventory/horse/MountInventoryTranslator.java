package org.geysermc.geyser.translator.inventory.horse;

import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.Container;

public class MountInventoryTranslator extends AbstractMountInventoryTranslator {
   public MountInventoryTranslator(int size) {
      super(size);
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      return slotInfoData.getContainerName().getContainer() == ContainerSlotType.HORSE_EQUIP ? slotInfoData.getSlot() : super.bedrockSlotToJava(slotInfoData);
   }

   @Override
   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, Container container) {
      return slot != 0 && slot != 1 ? super.javaSlotToBedrockContainer(slot, container) : new BedrockContainerSlot(ContainerSlotType.HORSE_EQUIP, slot);
   }
}
