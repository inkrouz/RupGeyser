package org.geysermc.geyser.translator.inventory;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftRecipeOptionalAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestActionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.geysermc.geyser.inventory.AnvilContainer;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.updater.AnvilInventoryUpdater;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.session.GeyserSession;

public class AnvilInventoryTranslator extends AbstractBlockInventoryTranslator<AnvilContainer> {
   public AnvilInventoryTranslator() {
      super(3, Blocks.ANVIL, ContainerType.ANVIL, AnvilInventoryUpdater.INSTANCE, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL);
   }

   protected boolean shouldHandleRequestFirst(ItemStackRequestAction action, AnvilContainer container) {
      return action.getType() == ItemStackRequestActionType.CRAFT_RECIPE_OPTIONAL;
   }

   protected ItemStackResponse translateSpecialRequest(GeyserSession session, AnvilContainer container, ItemStackRequest request) {
      CraftRecipeOptionalAction data = (CraftRecipeOptionalAction)request.getActions()[0];
      if (request.getFilterStrings().length != 0) {
         String name = request.getFilterStrings()[data.getFilteredStringIndex()];
         if (!Objects.equals(name, container.getNewName())) {
            container.checkForRename(session, name);
         }
      }

      return super.translateRequest(session, container, request);
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      return switch (slotInfoData.getContainerName().getContainer()) {
         case ANVIL_INPUT -> 0;
         case ANVIL_MATERIAL -> 1;
         case ANVIL_RESULT, CREATED_OUTPUT -> 2;
         default -> super.bedrockSlotToJava(slotInfoData);
      };
   }

   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, AnvilContainer container) {
      return switch (slot) {
         case 0 -> new BedrockContainerSlot(ContainerSlotType.ANVIL_INPUT, 1);
         case 1 -> new BedrockContainerSlot(ContainerSlotType.ANVIL_MATERIAL, 2);
         case 2 -> new BedrockContainerSlot(ContainerSlotType.ANVIL_RESULT, 50);
         default -> super.javaSlotToBedrockContainer(slot, container);
      };
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      return switch (slot) {
         case 0 -> 1;
         case 1 -> 2;
         case 2 -> 50;
         default -> super.javaSlotToBedrock(slot);
      };
   }

   public AnvilContainer createInventory(
      GeyserSession session, String name, int windowId, org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType containerType
   ) {
      return new AnvilContainer(session, name, windowId, this.size, containerType);
   }

   public void updateProperty(GeyserSession session, AnvilContainer container, int key, int value) {
      if (key == 0) {
         container.setJavaLevelCost(value);
         container.setUseJavaLevelCost(true);
         this.updateSlot(session, container, 1);
      }
   }

   @Nullable
   public ContainerType closeContainerType(AnvilContainer container) {
      return null;
   }
}
