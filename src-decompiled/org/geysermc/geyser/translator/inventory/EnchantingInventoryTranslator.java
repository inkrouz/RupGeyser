package org.geysermc.geyser.translator.inventory;

import java.util.Arrays;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.EnchantOptionData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestActionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.packet.PlayerEnchantOptionsPacket;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.EnchantingContainer;
import org.geysermc.geyser.inventory.GeyserEnchantOption;
import org.geysermc.geyser.inventory.updater.UIInventoryUpdater;
import org.geysermc.geyser.item.enchantment.Enchantment;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSets;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerButtonClickPacket;

public class EnchantingInventoryTranslator extends AbstractBlockInventoryTranslator<EnchantingContainer> {
   public EnchantingInventoryTranslator() {
      super(2, Blocks.ENCHANTING_TABLE, ContainerType.ENCHANTMENT, UIInventoryUpdater.INSTANCE);
   }

   public void updateProperty(GeyserSession session, EnchantingContainer container, int key, int value) {
      boolean shouldUpdate = false;
      int slotToUpdate;
      switch (key) {
         case 0:
         case 1:
         case 2:
            slotToUpdate = key;
            container.getGeyserEnchantOptions()[key].setXpCost(value);
            break;
         case 3:
         default:
            return;
         case 4:
         case 5:
         case 6:
            slotToUpdate = key - 4;
            int bedrockIndex = value;
            if (value != -1) {
               Enchantment enchantment = session.getRegistryCache().registry(JavaRegistries.ENCHANTMENT).byId(value);
               if (enchantment != null && enchantment.bedrockEnchantment() != null) {
                  bedrockIndex = enchantment.bedrockEnchantment().ordinal();
               } else {
                  bedrockIndex = -1;
               }
            }

            container.getGeyserEnchantOptions()[slotToUpdate].setEnchantIndex(bedrockIndex);
            break;
         case 7:
         case 8:
         case 9:
            slotToUpdate = key - 7;
            container.getGeyserEnchantOptions()[slotToUpdate].setEnchantLevel(value);
            shouldUpdate = true;
      }

      GeyserEnchantOption enchantOption = container.getGeyserEnchantOptions()[slotToUpdate];
      if (shouldUpdate && enchantOption.hasChanged()) {
         container.getEnchantOptions()[slotToUpdate] = enchantOption.build(session);
         PlayerEnchantOptionsPacket packet = new PlayerEnchantOptionsPacket();
         packet.getOptions().addAll(Arrays.asList(container.getEnchantOptions()));
         session.sendUpstreamPacket(packet);
      }
   }

   protected boolean shouldHandleRequestFirst(ItemStackRequestAction action, EnchantingContainer container) {
      return action.getType() == ItemStackRequestActionType.CRAFT_RECIPE;
   }

   public ItemStackResponse translateSpecialRequest(GeyserSession session, EnchantingContainer container, ItemStackRequest request) {
      CraftRecipeAction craftRecipeData = (CraftRecipeAction)request.getActions()[0];
      int javaSlot = -1;

      for (int i = 0; i < container.getEnchantOptions().length; i++) {
         EnchantOptionData enchantData = container.getEnchantOptions()[i];
         if (enchantData != null && craftRecipeData.getRecipeNetworkId() == enchantData.getEnchantNetId()) {
            javaSlot = container.getGeyserEnchantOptions()[i].getJavaIndex();
            break;
         }
      }

      if (javaSlot == -1) {
         return rejectRequest(request);
      } else {
         ServerboundContainerButtonClickPacket packet = new ServerboundContainerButtonClickPacket(container.getJavaId(), javaSlot);
         session.sendDownstreamGamePacket(packet);
         return acceptRequest(request, this.makeContainerEntries(session, container, IntSets.emptySet()));
      }
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      if (slotInfoData.getContainerName().getContainer() == ContainerSlotType.ENCHANTING_INPUT) {
         return 0;
      } else {
         return slotInfoData.getContainerName().getContainer() == ContainerSlotType.ENCHANTING_MATERIAL ? 1 : super.bedrockSlotToJava(slotInfoData);
      }
   }

   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, EnchantingContainer container) {
      if (slot == 0) {
         return new BedrockContainerSlot(ContainerSlotType.ENCHANTING_INPUT, 14);
      } else {
         return slot == 1 ? new BedrockContainerSlot(ContainerSlotType.ENCHANTING_MATERIAL, 15) : super.javaSlotToBedrockContainer(slot, container);
      }
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      if (slot == 0) {
         return 14;
      } else {
         return slot == 1 ? 15 : super.javaSlotToBedrock(slot);
      }
   }

   public EnchantingContainer createInventory(
      GeyserSession session, String name, int windowId, org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType containerType
   ) {
      return new EnchantingContainer(session, name, windowId, this.size, containerType);
   }

   @Nullable
   public ContainerType closeContainerType(EnchantingContainer container) {
      return null;
   }
}
