package org.geysermc.geyser.translator.inventory;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.inventory.updater.ContainerInventoryUpdater;
import org.geysermc.geyser.level.block.Blocks;

public class HopperInventoryTranslator extends AbstractBlockInventoryTranslator<Container> {
   public HopperInventoryTranslator() {
      super(5, Blocks.HOPPER, ContainerType.HOPPER, ContainerInventoryUpdater.INSTANCE);
   }

   @Override
   public BedrockContainerSlot javaSlotToBedrockContainer(int javaSlot, Container container) {
      return javaSlot < this.size ? new BedrockContainerSlot(ContainerSlotType.LEVEL_ENTITY, javaSlot) : super.javaSlotToBedrockContainer(javaSlot, container);
   }

   @Nullable
   @Override
   public ContainerType closeContainerType(Container container) {
      return ContainerType.HOPPER;
   }
}
