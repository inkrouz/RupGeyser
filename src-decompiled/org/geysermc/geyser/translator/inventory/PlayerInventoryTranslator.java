package org.geysermc.geyser.translator.inventory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftCreativeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DestroyAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DropAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.SwapAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.TransferItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket.Flag;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.PlayerInventory;
import org.geysermc.geyser.inventory.SlotType;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntIterator;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSet;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.skin.FakeHeadProvider;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundSetCreativeModeSlotPacket;

public class PlayerInventoryTranslator extends InventoryTranslator<PlayerInventory> {
   private static final IntFunction<ItemData> UNUSUABLE_CRAFTING_SPACE_BLOCK = InventoryUtils.createUnusableSpaceBlock(
      GeyserLocale.getLocaleStringLog("geyser.inventory.unusable_item.creative")
   );

   public PlayerInventoryTranslator() {
      super(46);
   }

   @Override
   public int getGridSize() {
      return 4;
   }

   public void updateInventory(GeyserSession session, PlayerInventory inventory) {
      updateCraftingGrid(session, inventory);
      InventoryContentPacket inventoryContentPacket = new InventoryContentPacket();
      inventoryContentPacket.setContainerId(0);
      ItemData[] contents = new ItemData[36];

      for (int i = 9; i < 36; i++) {
         contents[i] = inventory.getItem(i).getItemData(session);
      }

      for (int i = 36; i < 45; i++) {
         contents[i - 36] = inventory.getItem(i).getItemData(session);
      }

      inventoryContentPacket.setContents(Arrays.asList(contents));
      session.sendUpstreamPacket(inventoryContentPacket);
      InventoryContentPacket armorContentPacket = new InventoryContentPacket();
      armorContentPacket.setContainerId(120);
      contents = new ItemData[4];

      for (int i = 5; i < 9; i++) {
         GeyserItemStack item = inventory.getItem(i);
         contents[i - 5] = item.getItemData(session);
         if (i == 5 && item.is(Items.PLAYER_HEAD) && item.hasNonBaseComponents()) {
            FakeHeadProvider.setHead(session, session.getPlayerEntity(), item.getComponent(DataComponentTypes.PROFILE));
         }
      }

      armorContentPacket.setContents(Arrays.asList(contents));
      session.sendUpstreamPacket(armorContentPacket);
      InventoryContentPacket offhandPacket = new InventoryContentPacket();
      offhandPacket.setContainerId(119);
      offhandPacket.setContents(Collections.singletonList(inventory.getItem(45).getItemData(session)));
      session.sendUpstreamPacket(offhandPacket);
   }

   public static void updateCraftingGrid(GeyserSession session, PlayerInventory inventory) {
      for (int i = 1; i < 5; i++) {
         InventorySlotPacket slotPacket = new InventorySlotPacket();
         slotPacket.setContainerId(124);
         slotPacket.setSlot(i + 27);
         if (session.getGameMode() == GameMode.CREATIVE) {
            slotPacket.setItem(UNUSUABLE_CRAFTING_SPACE_BLOCK.apply(session.getUpstream().getProtocolVersion()));
         } else {
            slotPacket.setItem(inventory.getItem(i).getItemData(session));
         }

         session.sendUpstreamPacket(slotPacket);
      }
   }

   public void updateSlot(GeyserSession session, PlayerInventory inventory, int slot) {
      GeyserItemStack javaItem = inventory.getItem(slot);
      ItemData bedrockItem = javaItem.getItemData(session);
      if (slot == 5) {
         if (javaItem.is(Items.PLAYER_HEAD) && javaItem.hasNonBaseComponents()) {
            FakeHeadProvider.setHead(session, session.getPlayerEntity(), javaItem.getComponent(DataComponentTypes.PROFILE));
         } else {
            FakeHeadProvider.restoreOriginalSkin(session, session.getPlayerEntity());
         }
      }

      if (slot >= 1 && slot <= 44) {
         InventorySlotPacket slotPacket = new InventorySlotPacket();
         if (slot >= 9) {
            slotPacket.setContainerId(0);
            if (slot >= 36) {
               slotPacket.setSlot(slot - 36);
            } else {
               slotPacket.setSlot(slot);
            }
         } else if (slot >= 5) {
            slotPacket.setContainerId(120);
            slotPacket.setSlot(slot - 5);
         } else {
            slotPacket.setContainerId(124);
            slotPacket.setSlot(slot + 27);
         }

         slotPacket.setItem(bedrockItem);
         session.sendUpstreamPacket(slotPacket);
      } else if (slot == 45) {
         InventoryContentPacket offhandPacket = new InventoryContentPacket();
         offhandPacket.setContainerId(119);
         offhandPacket.setContents(Collections.singletonList(bedrockItem));
         session.sendUpstreamPacket(offhandPacket);
      }
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      int slotnum = slotInfoData.getSlot();
      switch (slotInfoData.getContainerName().getContainer()) {
         case HOTBAR_AND_INVENTORY:
         case HOTBAR:
         case INVENTORY:
            if (slotnum >= 9 && slotnum <= 35) {
               return slotnum;
            }

            if (slotnum >= 0 && slotnum <= 8) {
               return slotnum + 36;
            }
            break;
         case ARMOR:
            if (slotnum >= 0 && slotnum <= 3) {
               return slotnum + 5;
            }
            break;
         case OFFHAND:
            return 45;
         case CRAFTING_INPUT:
            if (slotnum >= 28 && 31 >= slotnum) {
               return slotnum - 27;
            }
            break;
         case CREATED_OUTPUT:
            return 0;
      }

      return slotnum;
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      return -1;
   }

   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, PlayerInventory inventory) {
      if (slot >= 36 && slot <= 44) {
         return new BedrockContainerSlot(ContainerSlotType.HOTBAR, slot - 36);
      } else if (slot >= 9 && slot <= 35) {
         return new BedrockContainerSlot(ContainerSlotType.INVENTORY, slot);
      } else if (slot >= 5 && slot <= 8) {
         return new BedrockContainerSlot(ContainerSlotType.ARMOR, slot - 5);
      } else if (slot == 45) {
         return new BedrockContainerSlot(ContainerSlotType.OFFHAND, 1);
      } else if (slot >= 1 && slot <= 4) {
         return new BedrockContainerSlot(ContainerSlotType.CRAFTING_INPUT, slot + 27);
      } else if (slot == 0) {
         return new BedrockContainerSlot(ContainerSlotType.CRAFTING_OUTPUT, 0);
      } else {
         throw new IllegalArgumentException("Unknown bedrock slot");
      }
   }

   @Override
   public SlotType getSlotType(int javaSlot) {
      return javaSlot == 0 ? SlotType.OUTPUT : SlotType.NORMAL;
   }

   public ItemStackResponse translateRequest(GeyserSession session, PlayerInventory inventory, ItemStackRequest request) {
      if (session.getGameMode() != GameMode.CREATIVE) {
         return super.translateRequest(session, inventory, request);
      } else {
         PlayerInventory playerInv = session.getPlayerInventory();
         IntSet affectedSlots = new IntOpenHashSet();

         for (ItemStackRequestAction action : request.getActions()) {
            switch (action.getType()) {
               case TAKE:
               case PLACE:
                  TransferItemStackRequestAction transferAction = (TransferItemStackRequestAction)action;
                  if (!this.checkNetId(session, inventory, transferAction.getSource()) || !this.checkNetId(session, inventory, transferAction.getDestination())
                     )
                   {
                     return rejectRequest(request);
                  }

                  if (isCraftingGrid(transferAction.getSource()) || isCraftingGrid(transferAction.getDestination())) {
                     return rejectRequest(request, false);
                  }

                  ItemStackResponse bundleResponse = BundleInventoryTranslator.handleBundle(session, this, inventory, request, true);
                  if (bundleResponse != null) {
                     return bundleResponse;
                  }

                  int sourceSlot = this.bedrockSlotToJava(transferAction.getSource());
                  int destSlot = this.bedrockSlotToJava(transferAction.getDestination());
                  if (destSlot == 5) {
                     GeyserItemStack javaItem = inventory.getItem(sourceSlot);
                     if (javaItem.is(Items.PLAYER_HEAD) && javaItem.hasNonBaseComponents()) {
                        FakeHeadProvider.setHead(session, session.getPlayerEntity(), javaItem.getComponent(DataComponentTypes.PROFILE));
                     }
                  } else if (sourceSlot == 5) {
                     FakeHeadProvider.restoreOriginalSkin(session, session.getPlayerEntity());
                  }

                  int transferAmount = transferAction.getCount();
                  if (isCursor(transferAction.getDestination())) {
                     GeyserItemStack sourceItemx = inventory.getItem(sourceSlot);
                     if (playerInv.getCursor().isEmpty()) {
                        playerInv.setCursor(sourceItemx.copy(0), session);
                     } else if (!InventoryUtils.canStack(sourceItemx, playerInv.getCursor())) {
                        return rejectRequest(request);
                     }

                     playerInv.getCursor().add(transferAmount);
                     sourceItemx.sub(transferAmount);
                     affectedSlots.add(sourceSlot);
                  } else if (isCursor(transferAction.getSource())) {
                     GeyserItemStack sourceItemx = playerInv.getCursor();
                     if (inventory.getItem(destSlot).isEmpty()) {
                        inventory.setItem(destSlot, sourceItemx.copy(0), session);
                     } else if (!InventoryUtils.canStack(sourceItemx, inventory.getItem(destSlot))) {
                        return rejectRequest(request);
                     }

                     inventory.getItem(destSlot).add(transferAmount);
                     sourceItemx.sub(transferAmount);
                     affectedSlots.add(destSlot);
                  } else {
                     GeyserItemStack sourceItemx = inventory.getItem(sourceSlot);
                     if (inventory.getItem(destSlot).isEmpty()) {
                        inventory.setItem(destSlot, sourceItemx.copy(0), session);
                     } else if (!InventoryUtils.canStack(sourceItemx, inventory.getItem(destSlot))) {
                        return rejectRequest(request);
                     }

                     inventory.getItem(destSlot).add(transferAmount);
                     sourceItemx.sub(transferAmount);
                     affectedSlots.add(sourceSlot);
                     affectedSlots.add(destSlot);
                  }
                  break;
               case SWAP:
                  SwapAction swapAction = (SwapAction)action;
                  if (!this.checkNetId(session, inventory, swapAction.getSource()) || !this.checkNetId(session, inventory, swapAction.getDestination())) {
                     return rejectRequest(request);
                  }

                  if (isCraftingGrid(swapAction.getSource()) || isCraftingGrid(swapAction.getDestination())) {
                     return rejectRequest(request, false);
                  }

                  if (isCursor(swapAction.getDestination())) {
                     int sourceSlotx = this.bedrockSlotToJava(swapAction.getSource());
                     GeyserItemStack sourceItemx = inventory.getItem(sourceSlotx);
                     GeyserItemStack destItem = playerInv.getCursor();
                     playerInv.setCursor(sourceItemx, session);
                     inventory.setItem(sourceSlotx, destItem, session);
                     affectedSlots.add(sourceSlotx);
                  } else if (isCursor(swapAction.getSource())) {
                     int destSlotx = this.bedrockSlotToJava(swapAction.getDestination());
                     GeyserItemStack sourceItemx = playerInv.getCursor();
                     GeyserItemStack destItem = inventory.getItem(destSlotx);
                     inventory.setItem(destSlotx, sourceItemx, session);
                     playerInv.setCursor(destItem, session);
                     affectedSlots.add(destSlotx);
                  } else {
                     int sourceSlotx = this.bedrockSlotToJava(swapAction.getSource());
                     int destSlotx = this.bedrockSlotToJava(swapAction.getDestination());
                     GeyserItemStack sourceItemx = inventory.getItem(sourceSlotx);
                     GeyserItemStack destItem = inventory.getItem(destSlotx);
                     inventory.setItem(destSlotx, sourceItemx, session);
                     inventory.setItem(sourceSlotx, destItem, session);
                     affectedSlots.add(sourceSlotx);
                     affectedSlots.add(destSlotx);
                  }
                  break;
               case DROP:
                  DropAction dropAction = (DropAction)action;
                  if (!this.checkNetId(session, inventory, dropAction.getSource())) {
                     return rejectRequest(request);
                  }

                  if (isCraftingGrid(dropAction.getSource())) {
                     return rejectRequest(request, false);
                  }

                  GeyserItemStack sourceItem;
                  if (isCursor(dropAction.getSource())) {
                     sourceItem = playerInv.getCursor();
                  } else {
                     int sourceSlot = this.bedrockSlotToJava(dropAction.getSource());
                     sourceItem = inventory.getItem(sourceSlot);
                     affectedSlots.add(sourceSlot);
                  }

                  if (sourceItem.isEmpty()) {
                     return rejectRequest(request);
                  }

                  ServerboundSetCreativeModeSlotPacket creativeDropPacket = new ServerboundSetCreativeModeSlotPacket(
                     (short)-1, sourceItem.getItemStack(dropAction.getCount())
                  );
                  session.sendDownstreamGamePacket(creativeDropPacket);
                  sourceItem.sub(dropAction.getCount());
                  break;
               case DESTROY:
                  DestroyAction destroyAction = (DestroyAction)action;
                  if (!this.checkNetId(session, inventory, destroyAction.getSource())) {
                     return rejectRequest(request);
                  }

                  if (isCraftingGrid(destroyAction.getSource())) {
                     return rejectRequest(request, false);
                  }

                  if (!isCursor(destroyAction.getSource())) {
                     int javaSlot = this.bedrockSlotToJava(destroyAction.getSource());
                     GeyserItemStack existingItem = inventory.getItem(javaSlot);
                     existingItem.sub(destroyAction.getCount());
                     affectedSlots.add(javaSlot);
                  } else {
                     playerInv.getCursor().sub(destroyAction.getCount());
                  }
                  break;
               default:
                  session.getGeyser().getLogger().error("Unknown crafting state induced by " + session.bedrockUsername());
                  return rejectRequest(request);
            }
         }

         IntIterator it = affectedSlots.iterator();

         while (it.hasNext()) {
            int slot = it.nextInt();
            sendCreativeAction(session, inventory, slot);
         }

         return acceptRequest(request, this.makeContainerEntries(session, inventory, affectedSlots));
      }
   }

   protected ItemStackResponse translateCreativeRequest(GeyserSession session, PlayerInventory inventory, ItemStackRequest request) {
      ItemStack javaCreativeItem = null;
      boolean bundle = false;
      IntSet affectedSlots = new IntOpenHashSet();
      InventoryTranslator.CraftState craftState = InventoryTranslator.CraftState.START;

      for (ItemStackRequestAction action : request.getActions()) {
         switch (action.getType()) {
            case TAKE:
            case PLACE:
               TransferItemStackRequestAction transferAction = (TransferItemStackRequestAction)action;
               if (craftState != InventoryTranslator.CraftState.DEPRECATED && craftState != InventoryTranslator.CraftState.TRANSFER) {
                  return rejectRequest(request);
               }

               craftState = InventoryTranslator.CraftState.TRANSFER;
               if (transferAction.getSource().getContainerName().getContainer() != ContainerSlotType.CREATED_OUTPUT) {
                  return rejectRequest(request);
               }

               if (isCursor(transferAction.getDestination())) {
                  if (session.getPlayerInventory().getCursor().isEmpty()) {
                     GeyserItemStack newItemStack = GeyserItemStack.from(session, javaCreativeItem);
                     session.getBundleCache().initialize(newItemStack);
                     newItemStack.setAmount(transferAction.getCount());
                     session.getPlayerInventory().setCursor(newItemStack, session);
                     bundle = newItemStack.getBundleData() != null;
                  } else {
                     session.getPlayerInventory().getCursor().add(transferAction.getCount());
                  }
               } else {
                  int destSlot = this.bedrockSlotToJava(transferAction.getDestination());
                  if (inventory.getItem(destSlot).isEmpty()) {
                     GeyserItemStack newItemStack = GeyserItemStack.from(session, javaCreativeItem);
                     session.getBundleCache().initialize(newItemStack);
                     newItemStack.setAmount(transferAction.getCount());
                     inventory.setItem(destSlot, newItemStack, session);
                     bundle = newItemStack.getBundleData() != null;
                  } else {
                     inventory.getItem(destSlot).add(transferAction.getCount());
                  }

                  affectedSlots.add(destSlot);
               }
               break;
            case SWAP:
            default:
               return rejectRequest(request);
            case DROP:
               if (craftState != InventoryTranslator.CraftState.DEPRECATED) {
                  return rejectRequest(request);
               }

               DropAction dropAction = (DropAction)action;
               if (dropAction.getSource().getContainerName().getContainer() != ContainerSlotType.CREATED_OUTPUT || dropAction.getSource().getSlot() != 50) {
                  return rejectRequest(request);
               }

               ItemStack dropStack;
               if (dropAction.getCount() == javaCreativeItem.getAmount()) {
                  dropStack = javaCreativeItem;
               } else {
                  dropStack = new ItemStack(javaCreativeItem.getId(), dropAction.getCount(), javaCreativeItem.getDataComponentsPatch());
               }

               ServerboundSetCreativeModeSlotPacket creativeDropPacket = new ServerboundSetCreativeModeSlotPacket((short)-1, dropStack);
               session.sendDownstreamGamePacket(creativeDropPacket);
               break;
            case DESTROY:
               DestroyAction destroyAction = (DestroyAction)action;
               if (craftState != InventoryTranslator.CraftState.DEPRECATED) {
                  return rejectRequest(request);
               }

               int sourceSlot = this.bedrockSlotToJava(destroyAction.getSource());
               inventory.setItem(sourceSlot, GeyserItemStack.EMPTY, session);
               affectedSlots.add(sourceSlot);
               break;
            case CRAFT_CREATIVE:
               CraftCreativeAction creativeAction = (CraftCreativeAction)action;
               if (craftState != InventoryTranslator.CraftState.START) {
                  return rejectRequest(request);
               }

               craftState = InventoryTranslator.CraftState.RECIPE_ID;
               int creativeId = creativeAction.getCreativeItemNetworkId() - 1;
               List<CreativeItemData> creativeItems = session.getItemMappings().getCreativeItems();
               if (creativeId < 0 || creativeId >= creativeItems.size()) {
                  return rejectRequest(request);
               }

               CreativeItemData creativeItem = creativeItems.get(creativeId);
               javaCreativeItem = ItemTranslator.translateToJava(session, creativeItem.getItem());
               break;
            case CRAFT_RESULTS_DEPRECATED:
               if (craftState != InventoryTranslator.CraftState.RECIPE_ID) {
                  return rejectRequest(request);
               }

               craftState = InventoryTranslator.CraftState.DEPRECATED;
         }
      }

      IntIterator it = affectedSlots.iterator();

      while (it.hasNext()) {
         int slot = it.nextInt();
         sendCreativeAction(session, inventory, slot);
      }

      return bundle ? rejectRequest(request, false) : acceptRequest(request, this.makeContainerEntries(session, inventory, affectedSlots));
   }

   private static void sendCreativeAction(GeyserSession session, Inventory inventory, int slot) {
      GeyserItemStack item = inventory.getItem(slot);
      ItemStack itemStack = item.isEmpty() ? new ItemStack(-1, 0, null) : item.getItemStack();
      ServerboundSetCreativeModeSlotPacket creativePacket = new ServerboundSetCreativeModeSlotPacket((short)slot, itemStack);
      session.sendDownstreamGamePacket(creativePacket);
   }

   private static boolean isCraftingGrid(ItemStackRequestSlotData slotInfoData) {
      return slotInfoData.getContainerName().getContainer() == ContainerSlotType.CRAFTING_INPUT;
   }

   public PlayerInventory createInventory(GeyserSession session, String name, int windowId, ContainerType containerType) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean canReuseInventory(GeyserSession session, @NonNull Inventory inventory, @NonNull Inventory previous) {
      return true;
   }

   public boolean prepareInventory(GeyserSession session, PlayerInventory inventory) {
      return true;
   }

   public void openInventory(GeyserSession session, PlayerInventory inventory) {
      ContainerOpenPacket containerOpenPacket = new ContainerOpenPacket();
      containerOpenPacket.setId((byte)0);
      containerOpenPacket.setType(org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType.INVENTORY);
      containerOpenPacket.setUniqueEntityId(-1L);
      containerOpenPacket.setBlockPosition(session.getPlayerEntity().bedrockPosition().toInt());
      session.sendUpstreamPacket(containerOpenPacket);
   }

   public void closeInventory(GeyserSession session, PlayerInventory inventory, boolean force) {
      if (force) {
         Vector3i pos = session.getPlayerEntity().bedrockPosition().toInt();
         UpdateBlockPacket packet = new UpdateBlockPacket();
         packet.setBlockPosition(pos);
         packet.setDefinition(session.getBlockMappings().getNetherPortalBlock());
         packet.setDataLayer(0);
         packet.getFlags().add(Flag.NETWORK);
         session.sendUpstreamPacket(packet);
         session.scheduleInEventLoop(() -> {
            BlockDefinition definition = session.getBlockMappings().getBedrockBlock(session.getGeyser().getWorldManager().blockAt(session, pos));
            packet.setDefinition(definition);
            packet.getFlags().add(Flag.PRIORITY);
            session.sendUpstreamPacket(packet);
         }, 50L, TimeUnit.MILLISECONDS);
      }
   }

   public void updateProperty(GeyserSession session, PlayerInventory inventory, int key, int value) {
   }
}
