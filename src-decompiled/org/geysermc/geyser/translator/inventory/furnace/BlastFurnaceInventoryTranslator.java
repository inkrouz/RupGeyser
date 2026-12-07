package org.geysermc.geyser.translator.inventory.furnace;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.level.block.Blocks;

public class BlastFurnaceInventoryTranslator extends AbstractFurnaceInventoryTranslator {
   public BlastFurnaceInventoryTranslator() {
      super(Blocks.BLAST_FURNACE, ContainerType.BLAST_FURNACE);
   }

   @Override
   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, Container container) {
      return slot == 0
         ? new BedrockContainerSlot(ContainerSlotType.BLAST_FURNACE_INGREDIENT, this.javaSlotToBedrock(slot))
         : super.javaSlotToBedrockContainer(slot, container);
   }

   @Nullable
   @Override
   public ContainerType closeContainerType(Container container) {
      return ContainerType.BLAST_FURNACE;
   }
}
