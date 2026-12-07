package org.geysermc.geyser.translator.inventory;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestActionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.TransferItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.SlotType;
import org.geysermc.geyser.inventory.StonecutterContainer;
import org.geysermc.geyser.inventory.click.Click;
import org.geysermc.geyser.inventory.click.ClickPlan;
import org.geysermc.geyser.inventory.recipe.GeyserStonecutterData;
import org.geysermc.geyser.inventory.updater.UIInventoryUpdater;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSet;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerButtonClickPacket;

public class StonecutterInventoryTranslator extends AbstractBlockInventoryTranslator<StonecutterContainer> {
   public StonecutterInventoryTranslator() {
      super(2, Blocks.STONECUTTER, ContainerType.STONECUTTER, UIInventoryUpdater.INSTANCE);
   }

   protected boolean shouldHandleRequestFirst(ItemStackRequestAction action, StonecutterContainer container) {
      return action.getType() == ItemStackRequestActionType.CRAFT_RECIPE;
   }

   protected ItemStackResponse translateSpecialRequest(GeyserSession session, StonecutterContainer container, ItemStackRequest request) {
      CraftRecipeAction data = (CraftRecipeAction)request.getActions()[0];
      GeyserStonecutterData craftingData = session.getStonecutterRecipes().get(data.getRecipeNetworkId());
      if (craftingData == null) {
         return rejectRequest(request);
      } else {
         ItemStack javaOutput = craftingData.output();
         int button = craftingData.buttonId();
         if (container.getStonecutterButton() != button) {
            ServerboundContainerButtonClickPacket packet = new ServerboundContainerButtonClickPacket(container.getJavaId(), button);
            session.sendDownstreamGamePacket(packet);
            container.setStonecutterButton(button);
         }

         if (container.getItem(1).getJavaId() != javaOutput.getId()) {
            container.setItem(1, GeyserItemStack.from(session, javaOutput), session);
         }

         GeyserItemStack input = container.getItem(0);
         if (input.isEmpty()) {
            return rejectRequest(request, false);
         } else {
            if (data.getNumberOfRequestedCrafts() > 1) {
               ItemStackRequestAction[] var9 = request.getActions();
               int var10 = var9.length;

               for (int var11 = 0; var11 < var10; var11++) {
                  if (var9[var11] instanceof TransferItemStackRequestAction transfer
                     && transfer.getSource().getContainerName().getContainer() == ContainerSlotType.CREATED_OUTPUT) {
                     ContainerSlotType destContainer = transfer.getDestination().getContainerName().getContainer();
                     if (destContainer == ContainerSlotType.HOTBAR
                        || destContainer == ContainerSlotType.HOTBAR_AND_INVENTORY
                        || destContainer == ContainerSlotType.INVENTORY) {
                        ClickPlan plan = new ClickPlan(session, this, container);
                        plan.add(Click.LEFT_SHIFT, 1);
                        plan.execute(true);
                        container.setItem(0, GeyserItemStack.EMPTY, session);
                        IntSet reportedSlots = plan.getAffectedSlots();
                        reportedSlots.add(0);
                        return acceptRequest(request, this.makeContainerEntries(session, container, reportedSlots));
                     }
                  }
               }
            }

            return this.translateRequest(session, container, request);
         }
      }
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      return switch (slotInfoData.getContainerName().getContainer()) {
         case STONECUTTER_INPUT -> 0;
         case STONECUTTER_RESULT, CREATED_OUTPUT -> 1;
         default -> super.bedrockSlotToJava(slotInfoData);
      };
   }

   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, StonecutterContainer container) {
      if (slot == 0) {
         return new BedrockContainerSlot(ContainerSlotType.STONECUTTER_INPUT, 3);
      } else {
         return slot == 1 ? new BedrockContainerSlot(ContainerSlotType.STONECUTTER_RESULT, 50) : super.javaSlotToBedrockContainer(slot, container);
      }
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      if (slot == 0) {
         return 3;
      } else {
         return slot == 1 ? 50 : super.javaSlotToBedrock(slot);
      }
   }

   @Override
   public SlotType getSlotType(int javaSlot) {
      return javaSlot == 1 ? SlotType.OUTPUT : super.getSlotType(javaSlot);
   }

   public StonecutterContainer createInventory(
      GeyserSession session, String name, int windowId, org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType containerType
   ) {
      return new StonecutterContainer(session, name, windowId, this.size, containerType);
   }

   @Nullable
   public ContainerType closeContainerType(StonecutterContainer container) {
      return ContainerType.STONECUTTER;
   }
}
