package org.geysermc.geyser.translator.inventory;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.CartographyContainer;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.updater.UIInventoryUpdater;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.session.GeyserSession;

public class CartographyInventoryTranslator extends AbstractBlockInventoryTranslator<CartographyContainer> {
   public CartographyInventoryTranslator() {
      super(3, Blocks.CARTOGRAPHY_TABLE, ContainerType.CARTOGRAPHY, UIInventoryUpdater.INSTANCE);
   }

   protected boolean shouldRejectItemPlace(
      GeyserSession session,
      CartographyContainer container,
      ContainerSlotType bedrockSourceContainer,
      int javaSourceSlot,
      ContainerSlotType bedrockDestinationContainer,
      int javaDestinationSlot
   ) {
      if (javaDestinationSlot == 0) {
         GeyserItemStack itemStack = javaSourceSlot == -1 ? session.getPlayerInventory().getCursor() : container.getItem(javaSourceSlot);
         return itemStack.is(Items.PAPER) || itemStack.is(Items.MAP);
      } else if (javaDestinationSlot == 1) {
         GeyserItemStack itemStack = javaSourceSlot == -1 ? session.getPlayerInventory().getCursor() : container.getItem(javaSourceSlot);
         return itemStack.is(Items.COMPASS) || itemStack.is(Items.FILLED_MAP);
      } else {
         return false;
      }
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      return switch (slotInfoData.getContainerName().getContainer()) {
         case CARTOGRAPHY_INPUT -> 0;
         case CARTOGRAPHY_ADDITIONAL -> 1;
         case CARTOGRAPHY_RESULT, CREATED_OUTPUT -> 2;
         default -> super.bedrockSlotToJava(slotInfoData);
      };
   }

   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, CartographyContainer container) {
      return switch (slot) {
         case 0 -> new BedrockContainerSlot(ContainerSlotType.CARTOGRAPHY_INPUT, 12);
         case 1 -> new BedrockContainerSlot(ContainerSlotType.CARTOGRAPHY_ADDITIONAL, 13);
         case 2 -> new BedrockContainerSlot(ContainerSlotType.CARTOGRAPHY_RESULT, 50);
         default -> super.javaSlotToBedrockContainer(slot, container);
      };
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      return switch (slot) {
         case 0 -> 12;
         case 1 -> 13;
         case 2 -> 50;
         default -> super.javaSlotToBedrock(slot);
      };
   }

   public CartographyContainer createInventory(
      GeyserSession session, String name, int windowId, org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType containerType
   ) {
      return new CartographyContainer(session, name, windowId, this.size, containerType);
   }

   @Nullable
   public ContainerType closeContainerType(CartographyContainer container) {
      return null;
   }
}
