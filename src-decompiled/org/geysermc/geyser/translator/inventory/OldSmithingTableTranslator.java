package org.geysermc.geyser.translator.inventory;

import java.util.function.IntFunction;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DropAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.PlaceAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.SwapAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.TakeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.inventory.updater.UIInventoryUpdater;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.InventoryUtils;

public class OldSmithingTableTranslator extends AbstractBlockInventoryTranslator<Container> {
   public static final OldSmithingTableTranslator INSTANCE = new OldSmithingTableTranslator();
   private static final IntFunction<ItemData> UPGRADE_TEMPLATE = InventoryUtils.getUpgradeTemplate();

   private OldSmithingTableTranslator() {
      super(3, Blocks.SMITHING_TABLE, ContainerType.SMITHING_TABLE, UIInventoryUpdater.INSTANCE);
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      return switch (slotInfoData.getContainerName().getContainer()) {
         case SMITHING_TABLE_INPUT -> 0;
         case SMITHING_TABLE_MATERIAL -> 1;
         case SMITHING_TABLE_RESULT, CREATED_OUTPUT -> 2;
         default -> super.bedrockSlotToJava(slotInfoData);
      };
   }

   @Override
   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, Container container) {
      return switch (slot) {
         case 0 -> new BedrockContainerSlot(ContainerSlotType.SMITHING_TABLE_INPUT, 51);
         case 1 -> new BedrockContainerSlot(ContainerSlotType.SMITHING_TABLE_MATERIAL, 52);
         case 2 -> new BedrockContainerSlot(ContainerSlotType.SMITHING_TABLE_RESULT, 50);
         default -> super.javaSlotToBedrockContainer(slot, container);
      };
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      return switch (slot) {
         case 0 -> 51;
         case 1 -> 52;
         case 2 -> 50;
         default -> super.javaSlotToBedrock(slot);
      };
   }

   public boolean shouldHandleRequestFirst(ItemStackRequestAction action, Container container) {
      return true;
   }

   protected ItemStackResponse translateSpecialRequest(GeyserSession session, Container container, ItemStackRequest request) {
      for (ItemStackRequestAction action : request.getActions()) {
         switch (action.getType()) {
            case DROP:
               if (this.isInvalidAction(((DropAction)action).getSource())) {
                  return rejectRequest(request, false);
               }
               break;
            case TAKE:
               if (this.isInvalidAction(((TakeAction)action).getSource()) || this.isInvalidAction(((TakeAction)action).getDestination())) {
                  return rejectRequest(request, false);
               }
               break;
            case SWAP:
               if (this.isInvalidAction(((SwapAction)action).getSource()) || this.isInvalidAction(((SwapAction)action).getDestination())) {
                  return rejectRequest(request, false);
               }
               break;
            case PLACE:
               if (this.isInvalidAction(((PlaceAction)action).getSource()) || this.isInvalidAction(((PlaceAction)action).getDestination())) {
                  return rejectRequest(request, false);
               }
         }
      }

      return super.translateRequest(session, container, request);
   }

   private boolean isInvalidAction(ItemStackRequestSlotData slotData) {
      return slotData.getContainerName().getContainer().equals(ContainerSlotType.SMITHING_TABLE_TEMPLATE);
   }

   @Override
   public void openInventory(GeyserSession session, Container container) {
      super.openInventory(session, container);
      InventorySlotPacket slotPacket = new InventorySlotPacket();
      slotPacket.setContainerId(124);
      slotPacket.setSlot(53);
      slotPacket.setItem(UPGRADE_TEMPLATE.apply(session.getUpstream().getProtocolVersion()));
      session.sendUpstreamPacket(slotPacket);
   }

   @Nullable
   @Override
   public ContainerType closeContainerType(Container container) {
      return null;
   }
}
