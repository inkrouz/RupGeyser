package org.geysermc.geyser.translator.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.AutoCraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ConsumeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftResultsDeprecatedAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DropAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.SwapAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.TransferItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseSlot;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseStatus;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackResponsePacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.CartographyContainer;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.PlayerInventory;
import org.geysermc.geyser.inventory.SlotType;
import org.geysermc.geyser.inventory.click.Click;
import org.geysermc.geyser.inventory.click.ClickPlan;
import org.geysermc.geyser.inventory.recipe.GeyserRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserShapedRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserShapelessRecipe;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntIterator;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSortedSet;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.skin.FakeHeadProvider;
import org.geysermc.geyser.translator.inventory.chest.DoubleChestInventoryTranslator;
import org.geysermc.geyser.translator.inventory.chest.SingleChestInventoryTranslator;
import org.geysermc.geyser.translator.inventory.furnace.BlastFurnaceInventoryTranslator;
import org.geysermc.geyser.translator.inventory.furnace.FurnaceInventoryTranslator;
import org.geysermc.geyser.translator.inventory.furnace.SmokerInventoryTranslator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.geyser.util.ItemUtils;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.EmptySlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;

public abstract class InventoryTranslator<Type extends Inventory> {
   public static final InventoryTranslator<PlayerInventory> PLAYER_INVENTORY_TRANSLATOR = new PlayerInventoryTranslator();
   private static final Map<ContainerType, InventoryTranslator<? extends Inventory>> INVENTORY_TRANSLATORS = new EnumMap<ContainerType, InventoryTranslator<? extends Inventory>>(
      ContainerType.class
   ) {
      {
         this.put(ContainerType.GENERIC_9X1, new SingleChestInventoryTranslator(9));
         this.put(ContainerType.GENERIC_9X2, new SingleChestInventoryTranslator(18));
         this.put(ContainerType.GENERIC_9X3, new SingleChestInventoryTranslator(27));
         this.put(ContainerType.GENERIC_9X4, new DoubleChestInventoryTranslator(36));
         this.put(ContainerType.GENERIC_9X5, new DoubleChestInventoryTranslator(45));
         this.put(ContainerType.GENERIC_9X6, new DoubleChestInventoryTranslator(54));
         this.put(ContainerType.FURNACE, new FurnaceInventoryTranslator());
         this.put(ContainerType.BLAST_FURNACE, new BlastFurnaceInventoryTranslator());
         this.put(ContainerType.SMOKER, new SmokerInventoryTranslator());
         this.put(ContainerType.ANVIL, new AnvilInventoryTranslator());
         this.put(ContainerType.BEACON, new BeaconInventoryTranslator());
         this.put(ContainerType.BREWING_STAND, new BrewingInventoryTranslator());
         this.put(ContainerType.CARTOGRAPHY, new CartographyInventoryTranslator());
         this.put(ContainerType.CRAFTER_3x3, new CrafterInventoryTranslator());
         this.put(ContainerType.CRAFTING, new CraftingInventoryTranslator());
         this.put(ContainerType.ENCHANTMENT, new EnchantingInventoryTranslator());
         this.put(ContainerType.HOPPER, new HopperInventoryTranslator());
         this.put(ContainerType.GENERIC_3X3, new Generic3X3InventoryTranslator());
         this.put(ContainerType.GRINDSTONE, new GrindstoneInventoryTranslator());
         this.put(ContainerType.LOOM, new LoomInventoryTranslator());
         this.put(ContainerType.MERCHANT, new MerchantInventoryTranslator());
         this.put(ContainerType.SHULKER_BOX, new ShulkerInventoryTranslator());
         this.put(ContainerType.SMITHING, new SmithingInventoryTranslator());
         this.put(ContainerType.STONECUTTER, new StonecutterInventoryTranslator());
         this.put(ContainerType.LECTERN, new LecternInventoryTranslator());
      }
   };
   public static final int PLAYER_INVENTORY_SIZE = 36;
   public static final int PLAYER_INVENTORY_OFFSET = 9;
   public final int size;

   public boolean requiresOpeningDelay(GeyserSession session, Type inventory) {
      return false;
   }

   public boolean canReuseInventory(GeyserSession session, @NonNull Inventory inventory, @NonNull Inventory previous) {
      return inventory.getContainerType() != null
            && previous.getContainerType() != null
            && Objects.equals(inventory.getContainerType(), previous.getContainerType())
            && Objects.equals(inventory.getTitle(), previous.getTitle())
            && inventory.getSize() == previous.getSize()
         ? previous.getHolderId() != -1L || previous.getHolderPosition() != Vector3i.ZERO
         : false;
   }

   public abstract boolean prepareInventory(GeyserSession session, Type inventory);

   public abstract void openInventory(GeyserSession session, Type inventory);

   public abstract void closeInventory(GeyserSession session, Type inventory, boolean force);

   public abstract void updateProperty(GeyserSession session, Type inventory, int key, int value);

   public abstract void updateInventory(GeyserSession session, Type inventory);

   public abstract void updateSlot(GeyserSession session, Type inventory, int slot);

   public abstract int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData);

   public abstract int javaSlotToBedrock(int javaSlot);

   public abstract BedrockContainerSlot javaSlotToBedrockContainer(int javaSlot, Type inventory);

   public abstract SlotType getSlotType(int javaSlot);

   public abstract Type createInventory(GeyserSession session, String name, int windowId, ContainerType containerType);

   public int getGridSize() {
      return -1;
   }

   protected boolean shouldRejectItemPlace(
      GeyserSession session,
      Type inventory,
      ContainerSlotType bedrockSourceContainer,
      int javaSourceSlot,
      ContainerSlotType bedrockDestinationContainer,
      int javaDestinationSlot
   ) {
      return false;
   }

   protected boolean shouldHandleRequestFirst(ItemStackRequestAction action, Type inventory) {
      return false;
   }

   protected ItemStackResponse translateSpecialRequest(GeyserSession session, Type inventory, ItemStackRequest request) {
      return rejectRequest(request);
   }

   public final void translateRequests(GeyserSession session, Type inventory, List<ItemStackRequest> requests) {
      boolean refresh = false;
      ItemStackResponsePacket responsePacket = new ItemStackResponsePacket();

      for (ItemStackRequest request : requests) {
         ItemStackResponse response;
         if (request.getActions().length > 0) {
            ItemStackRequestAction firstAction = request.getActions()[0];
            if (this.shouldHandleRequestFirst(firstAction, inventory)) {
               response = this.translateSpecialRequest(session, inventory, request);
            } else {
               response = switch (firstAction.getType()) {
                  case CRAFT_RECIPE -> this.translateCraftingRequest(session, inventory, request);
                  case CRAFT_RECIPE_AUTO -> this.translateAutoCraftingRequest(session, inventory, request);
                  case CRAFT_CREATIVE -> this.translateCreativeRequest(session, inventory, request);
                  default -> this.translateRequest(session, inventory, request);
               };
            }
         } else {
            response = rejectRequest(request);
         }

         if (response.getResult() != ItemStackResponseStatus.OK) {
            refresh = true;
         }

         responsePacket.getEntries().add(response);
      }

      session.sendUpstreamPacket(responsePacket);
      if (refresh) {
         InventoryUtils.updateCursor(session);
         this.updateInventory(session, inventory);
      }

      inventory.resetNextStateId();
   }

   public ItemStackResponse translateRequest(GeyserSession session, Type inventory, ItemStackRequest request) {
      ClickPlan plan = new ClickPlan(session, this, inventory);
      IntSet affectedSlots = new IntOpenHashSet();
      int pendingOutput = 0;
      int savedTempSlot = -1;

      for (ItemStackRequestAction action : request.getActions()) {
         GeyserItemStack cursor = session.getPlayerInventory().getCursor();
         switch (action.getType()) {
            case CRAFT_RECIPE:
            case CRAFT_RECIPE_AUTO:
            case CRAFT_NON_IMPLEMENTED_DEPRECATED:
            case CRAFT_RESULTS_DEPRECATED:
            case CRAFT_RECIPE_OPTIONAL:
            case CRAFT_LOOM:
            case CRAFT_REPAIR_AND_DISENCHANT:
            case MINE_BLOCK:
               break;
            case CRAFT_CREATIVE:
            default:
               return rejectRequest(request);
            case TAKE:
            case PLACE:
               TransferItemStackRequestAction transferAction = (TransferItemStackRequestAction)action;
               if (this.checkNetId(session, inventory, transferAction.getSource()) && this.checkNetId(session, inventory, transferAction.getDestination())) {
                  ItemStackResponse bundleResponse = BundleInventoryTranslator.handleBundle(session, this, inventory, request, false);
                  if (bundleResponse != null) {
                     return bundleResponse;
                  }

                  int sourceSlotxx = this.bedrockSlotToJava(transferAction.getSource());
                  int destSlotx = this.bedrockSlotToJava(transferAction.getDestination());
                  boolean isSourceCursorx = isCursor(transferAction.getSource());
                  boolean isDestCursorx = isCursor(transferAction.getDestination());
                  if (this instanceof PlayerInventoryTranslator) {
                     if (destSlotx == 5) {
                        GeyserItemStack javaItem = inventory.getItem(sourceSlotxx);
                        if (javaItem.is(Items.PLAYER_HEAD) && javaItem.hasNonBaseComponents()) {
                           FakeHeadProvider.setHead(session, session.getPlayerEntity(), javaItem.getComponent(DataComponentTypes.PROFILE));
                        }
                     } else if (sourceSlotxx == 5) {
                        FakeHeadProvider.restoreOriginalSkin(session, session.getPlayerEntity());
                     }
                  }

                  if (this.shouldRejectItemPlace(
                     session,
                     inventory,
                     transferAction.getSource().getContainerName().getContainer(),
                     isSourceCursorx ? -1 : sourceSlotxx,
                     transferAction.getDestination().getContainerName().getContainer(),
                     isDestCursorx ? -1 : destSlotx
                  )) {
                     return rejectRequest(request, false);
                  }

                  if (pendingOutput == 0
                     && !isSourceCursorx
                     && this.getSlotType(sourceSlotxx) == SlotType.OUTPUT
                     && transferAction.getCount() < plan.getItem(sourceSlotxx).getAmount()) {
                     if (isDestCursorx) {
                        return rejectRequest(request);
                     }

                     if (!plan.getCursor().isEmpty()) {
                        savedTempSlot = findTempSlot(plan, plan.getCursor(), true);
                        if (savedTempSlot == -1) {
                           return rejectRequest(request);
                        }

                        plan.add(Click.LEFT, savedTempSlot);
                     }

                     pendingOutput = plan.getItem(sourceSlotxx).getAmount();
                     plan.add(Click.LEFT, sourceSlotxx);
                  }

                  if (pendingOutput > 0) {
                     if (isSourceCursorx
                        || this.getSlotType(sourceSlotxx) != SlotType.OUTPUT
                        || transferAction.getCount() > pendingOutput
                        || destSlotx == savedTempSlot
                        || isDestCursorx) {
                        return rejectRequest(request);
                     }

                     GeyserItemStack destItem = plan.getItem(destSlotx);
                     if (!destItem.isEmpty() && !InventoryUtils.canStack(destItem, plan.getCursor())) {
                        return rejectRequest(request);
                     }

                     if (pendingOutput == transferAction.getCount()) {
                        plan.add(Click.LEFT, destSlotx);
                     } else {
                        for (int i = 0; i < transferAction.getCount(); i++) {
                           plan.add(Click.RIGHT, destSlotx);
                        }
                     }

                     pendingOutput -= transferAction.getCount();
                     if (pendingOutput != plan.getCursor().getAmount()) {
                        return rejectRequest(request);
                     }

                     if (pendingOutput == 0 && savedTempSlot != -1) {
                        plan.add(Click.LEFT, savedTempSlot);
                        savedTempSlot = -1;
                     }
                  } else {
                     if (isSourceCursorx && isDestCursorx) {
                        return rejectRequest(request);
                     }

                     if (isSourceCursorx) {
                        int sourceAmount = cursor.getAmount();
                        if (transferAction.getCount() == sourceAmount) {
                           plan.add(Click.LEFT, destSlotx);
                        } else {
                           for (int i = 0; i < transferAction.getCount(); i++) {
                              plan.add(Click.RIGHT, destSlotx);
                           }
                        }
                     } else if (isDestCursorx) {
                        GeyserItemStack sourceItem = plan.getItem(sourceSlotxx);
                        int sourceAmount = sourceItem.getAmount();
                        if (cursor.isEmpty()) {
                           if (transferAction.getCount() == sourceAmount) {
                              plan.add(Click.LEFT, sourceSlotxx);
                           } else if (transferAction.getCount() == sourceAmount - sourceAmount / 2) {
                              plan.add(Click.RIGHT, sourceSlotxx);
                           } else {
                              plan.add(Click.LEFT, sourceSlotxx);

                              for (int i = 0; i < sourceAmount - transferAction.getCount(); i++) {
                                 plan.add(Click.RIGHT, sourceSlotxx);
                              }
                           }
                        } else {
                           if (!InventoryUtils.canStack(cursor, plan.getItem(sourceSlotxx))) {
                              return rejectRequest(request);
                           }

                           if (transferAction.getCount() != sourceAmount) {
                              int tempSlot = findTempSlot(plan, cursor, false, sourceSlotxx);
                              if (tempSlot == -1) {
                                 return rejectRequest(request);
                              }

                              plan.add(Click.LEFT, tempSlot);
                              plan.add(Click.LEFT, sourceSlotxx);

                              for (int i = 0; i < transferAction.getCount(); i++) {
                                 plan.add(Click.RIGHT, tempSlot);
                              }

                              plan.add(Click.LEFT, sourceSlotxx);
                              plan.add(Click.LEFT, tempSlot);
                           } else {
                              if (this.getSlotType(sourceSlotxx).equals(SlotType.NORMAL)) {
                                 plan.add(Click.LEFT, sourceSlotxx);
                              }

                              plan.add(Click.LEFT, sourceSlotxx);
                           }
                        }
                     } else {
                        int tempSlot = -1;
                        if (!plan.getCursor().isEmpty()) {
                           tempSlot = findTempSlot(plan, cursor, this.getSlotType(sourceSlotxx) != SlotType.NORMAL, sourceSlotxx, destSlotx);
                           if (tempSlot == -1) {
                              return rejectRequest(request);
                           }

                           plan.add(Click.LEFT, tempSlot);
                        }

                        this.transferSlot(plan, sourceSlotxx, destSlotx, transferAction.getCount());
                        if (tempSlot != -1) {
                           plan.add(Click.LEFT, tempSlot);
                        }
                     }
                  }
                  break;
               }

               if (session.getGeyser().config().debugMode()) {
                  session.getGeyser().getLogger().error("DEBUG: About to reject TAKE/PLACE request made by " + session.bedrockUsername());
                  this.dumpStackRequestDetails(session, inventory, transferAction.getSource(), transferAction.getDestination());
               }

               return rejectRequest(request);
            case SWAP:
               SwapAction swapAction = (SwapAction)action;
               ItemStackRequestSlotData source = swapAction.getSource();
               ItemStackRequestSlotData destination = swapAction.getDestination();
               if (this.checkNetId(session, inventory, source) && this.checkNetId(session, inventory, destination)) {
                  int sourceSlotx = this.bedrockSlotToJava(source);
                  int destSlot = this.bedrockSlotToJava(destination);
                  boolean isSourceCursor = isCursor(source);
                  boolean isDestCursor = isCursor(destination);
                  if (this.shouldRejectItemPlace(
                     session,
                     inventory,
                     source.getContainerName().getContainer(),
                     isSourceCursor ? -1 : sourceSlotx,
                     destination.getContainerName().getContainer(),
                     isDestCursor ? -1 : destSlot
                  )) {
                     return rejectRequest(request, false);
                  }

                  if (!isSourceCursor && destination.getContainerName().getContainer() == ContainerSlotType.HOTBAR
                     || destination.getContainerName().getContainer() == ContainerSlotType.HOTBAR_AND_INVENTORY) {
                     Click click = InventoryUtils.getClickForHotbarSwap(destination.getSlot());
                     if (click != null) {
                        plan.add(click, sourceSlotx);
                        break;
                     }
                  }

                  if (isSourceCursor && isDestCursor) {
                     return rejectRequest(request);
                  }

                  if (isSourceCursor) {
                     if (InventoryUtils.canStack(cursor, plan.getItem(destSlot))) {
                        return rejectRequest(request);
                     }

                     plan.add(
                        !BundleInventoryTranslator.isBundle(plan, destSlot) && !BundleInventoryTranslator.isBundle(cursor) ? Click.LEFT : Click.RIGHT, destSlot
                     );
                  } else if (isDestCursor) {
                     if (InventoryUtils.canStack(cursor, plan.getItem(sourceSlotx))) {
                        return rejectRequest(request);
                     }

                     plan.add(
                        !BundleInventoryTranslator.isBundle(plan, sourceSlotx) && !BundleInventoryTranslator.isBundle(cursor) ? Click.LEFT : Click.RIGHT,
                        sourceSlotx
                     );
                  } else {
                     if (!cursor.isEmpty()) {
                        return rejectRequest(request);
                     }

                     if (sourceSlotx == destSlot) {
                        return rejectRequest(request);
                     }

                     if (InventoryUtils.canStack(plan.getItem(sourceSlotx), plan.getItem(destSlot))) {
                        return rejectRequest(request);
                     }

                     plan.add(Click.LEFT, sourceSlotx);
                     plan.add(
                        !BundleInventoryTranslator.isBundle(plan, sourceSlotx) && !BundleInventoryTranslator.isBundle(plan, destSlot)
                           ? Click.LEFT
                           : Click.RIGHT,
                        destSlot
                     );
                     plan.add(Click.LEFT, sourceSlotx);
                  }
                  break;
               }

               if (session.getGeyser().config().debugMode()) {
                  session.getGeyser().getLogger().error("DEBUG: About to reject SWAP request made by " + session.bedrockUsername());
                  this.dumpStackRequestDetails(session, inventory, source, destination);
               }

               return rejectRequest(request);
            case DROP:
               DropAction dropAction = (DropAction)action;
               if (!this.checkNetId(session, inventory, dropAction.getSource())) {
                  return rejectRequest(request);
               }

               if (isCursor(dropAction.getSource())) {
                  int sourceAmount = plan.getCursor().getAmount();
                  if (dropAction.getCount() == sourceAmount) {
                     plan.add(Click.LEFT_OUTSIDE, -999);
                  } else {
                     for (int i = 0; i < dropAction.getCount(); i++) {
                        plan.add(Click.RIGHT_OUTSIDE, -999);
                     }
                  }
               } else {
                  int sourceSlot = this.bedrockSlotToJava(dropAction.getSource());
                  int sourceAmount = plan.getItem(sourceSlot).getAmount();
                  if (dropAction.getCount() == sourceAmount && sourceAmount > 1) {
                     plan.add(Click.DROP_ALL, sourceSlot);
                  } else {
                     for (int i = 0; i < dropAction.getCount(); i++) {
                        plan.add(Click.DROP_ONE, sourceSlot);
                     }
                  }
               }
               break;
            case CONSUME:
               if (inventory instanceof CartographyContainer) {
                  ConsumeAction consumeData = (ConsumeAction)action;
                  int sourceSlot = this.bedrockSlotToJava(consumeData.getSource());
                  if (sourceSlot == 0 && inventory.getItem(1).isEmpty() || sourceSlot == 1 && inventory.getItem(0).isEmpty()) {
                     return rejectRequest(request, false);
                  }

                  if (sourceSlot == 1) {
                     GeyserItemStack item = inventory.getItem(sourceSlot);
                     item.setAmount(item.getAmount() - consumeData.getCount());
                     if (item.isEmpty()) {
                        inventory.setItem(sourceSlot, GeyserItemStack.EMPTY, session);
                     }

                     GeyserItemStack itemZero = inventory.getItem(0);
                     itemZero.setAmount(itemZero.getAmount() - consumeData.getCount());
                     if (itemZero.isEmpty()) {
                        inventory.setItem(0, GeyserItemStack.EMPTY, session);
                     }
                  }

                  affectedSlots.add(sourceSlot);
               }
         }
      }

      if (pendingOutput != 0) {
         return rejectRequest(request);
      } else {
         plan.execute(false);
         affectedSlots.addAll(plan.getAffectedSlots());
         return acceptRequest(request, this.makeContainerEntries(session, inventory, affectedSlots));
      }
   }

   public ItemStackResponse translateCraftingRequest(GeyserSession session, Type inventory, ItemStackRequest request) {
      int resultSize = 0;
      InventoryTranslator.CraftState craftState = InventoryTranslator.CraftState.START;
      int leftover = 0;
      ClickPlan plan = new ClickPlan(session, this, inventory);
      IntSet affectedSlots = new IntOpenHashSet();

      for (ItemStackRequestAction action : request.getActions()) {
         switch (action.getType()) {
            case CRAFT_RECIPE:
               if (craftState != InventoryTranslator.CraftState.START) {
                  return rejectRequest(request);
               }

               craftState = InventoryTranslator.CraftState.RECIPE_ID;
               break;
            case CRAFT_RECIPE_AUTO:
            case CRAFT_CREATIVE:
            case SWAP:
            case DROP:
            case CRAFT_NON_IMPLEMENTED_DEPRECATED:
            default:
               return rejectRequest(request);
            case TAKE:
            case PLACE:
               TransferItemStackRequestAction transferAction = (TransferItemStackRequestAction)action;
               if (craftState != InventoryTranslator.CraftState.INGREDIENTS && craftState != InventoryTranslator.CraftState.TRANSFER) {
                  return rejectRequest(request);
               }

               craftState = InventoryTranslator.CraftState.TRANSFER;
               if (transferAction.getSource().getContainerName().getContainer() != ContainerSlotType.CREATED_OUTPUT) {
                  return rejectRequest(request);
               }

               if (transferAction.getCount() <= 0) {
                  return rejectRequest(request);
               }

               int sourceSlot = this.bedrockSlotToJava(transferAction.getSource());
               int destSlot = this.bedrockSlotToJava(transferAction.getDestination());
               if (isCursor(transferAction.getDestination())) {
                  plan.add(Click.LEFT, sourceSlot);
                  craftState = InventoryTranslator.CraftState.DONE;
               } else if (leftover != 0) {
                  if (transferAction.getCount() > leftover) {
                     return rejectRequest(request);
                  }

                  if (transferAction.getCount() == leftover) {
                     plan.add(Click.LEFT, destSlot);
                  } else {
                     for (int i = 0; i < transferAction.getCount(); i++) {
                        plan.add(Click.RIGHT, destSlot);
                     }
                  }

                  leftover -= transferAction.getCount();
               } else {
                  int remainder = transferAction.getCount() % resultSize;
                  int timesToCraft = transferAction.getCount() / resultSize;
                  if (plan.getCursor().isEmpty()) {
                     for (int i = 0; i < timesToCraft; i++) {
                        plan.add(Click.LEFT, sourceSlot);
                        plan.add(Click.LEFT, destSlot);
                     }
                  } else {
                     GeyserItemStack cursor = session.getPlayerInventory().getCursor();
                     int tempSlot = findTempSlot(plan, cursor, true, sourceSlot, destSlot);
                     if (tempSlot == -1) {
                        return rejectRequest(request);
                     }

                     plan.add(Click.LEFT, tempSlot);

                     for (int i = 0; i < timesToCraft; i++) {
                        plan.add(Click.LEFT, sourceSlot);
                        plan.add(Click.LEFT, destSlot);
                     }

                     plan.add(Click.LEFT, tempSlot);
                  }

                  if (remainder > 0) {
                     plan.add(Click.LEFT, 0);

                     for (int i = 0; i < remainder; i++) {
                        plan.add(Click.RIGHT, destSlot);
                     }

                     leftover = resultSize - remainder;
                  }
               }
               break;
            case CONSUME:
               if (craftState != InventoryTranslator.CraftState.DEPRECATED && craftState != InventoryTranslator.CraftState.INGREDIENTS) {
                  return rejectRequest(request);
               }

               craftState = InventoryTranslator.CraftState.INGREDIENTS;
               affectedSlots.add(this.bedrockSlotToJava(((ConsumeAction)action).getSource()));
               break;
            case CRAFT_RESULTS_DEPRECATED:
               CraftResultsDeprecatedAction deprecatedCraftAction = (CraftResultsDeprecatedAction)action;
               if (craftState != InventoryTranslator.CraftState.RECIPE_ID) {
                  return rejectRequest(request);
               }

               craftState = InventoryTranslator.CraftState.DEPRECATED;
               if (deprecatedCraftAction.getResultItems().length != 1) {
                  return rejectRequest(request);
               }

               resultSize = deprecatedCraftAction.getResultItems()[0].getCount();
               int timesCrafted = deprecatedCraftAction.getTimesCrafted();
               if (resultSize <= 0 || timesCrafted <= 0) {
                  return rejectRequest(request);
               }
         }
      }

      plan.execute(false);
      affectedSlots.addAll(plan.getAffectedSlots());
      return acceptRequest(request, this.makeContainerEntries(session, inventory, affectedSlots));
   }

   public ItemStackResponse translateAutoCraftingRequest(GeyserSession session, Type inventory, ItemStackRequest request) {
      int gridSize = this.getGridSize();
      if (gridSize == -1) {
         return rejectRequest(request);
      } else {
         int gridDimensions = gridSize == 4 ? 2 : 3;
         List<SlotDisplay> ingredients = Collections.emptyList();
         SlotDisplay output = null;
         int recipeWidth = 0;
         int ingRemaining = 0;
         int ingredientIndex = -1;
         Int2IntMap consumedSlots = new Int2IntOpenHashMap();
         int prioritySlot = -1;
         int timesCrafted = 0;
         Int2ObjectMap<Int2IntMap> ingredientMap = new Int2ObjectOpenHashMap<>();
         InventoryTranslator.CraftState craftState = InventoryTranslator.CraftState.START;
         ClickPlan plan = new ClickPlan(session, this, inventory);
         ItemStackRequestAction[] maxLoops = request.getActions();
         int loops = maxLoops.length;
         int done = 0;

         while (true) {
            label173: {
               if (done < loops) {
                  ItemStackRequestAction action = maxLoops[done];
                  switch (action.getType()) {
                     case CRAFT_RECIPE_AUTO:
                        AutoCraftRecipeAction autoCraftAction = (AutoCraftRecipeAction)action;
                        if (craftState != InventoryTranslator.CraftState.START) {
                           return rejectRequest(request);
                        }

                        craftState = InventoryTranslator.CraftState.RECIPE_ID;
                        int recipeId = autoCraftAction.getRecipeNetworkId();
                        GeyserRecipe recipe = session.getCraftingRecipes().get(recipeId);
                        if (recipe == null) {
                           return rejectRequest(request);
                        }

                        if (!plan.getCursor().isEmpty()) {
                           return rejectRequest(request);
                        }

                        for (int i = 1; i <= gridSize; i++) {
                           if (!inventory.getItem(i).isEmpty()) {
                              return rejectRequest(request);
                           }
                        }

                        if (recipe.isShaped()) {
                           GeyserShapedRecipe shapedRecipe = (GeyserShapedRecipe)recipe;
                           ingredients = shapedRecipe.ingredients();
                           recipeWidth = shapedRecipe.width();
                           output = shapedRecipe.result();
                           if (recipeWidth > gridDimensions || shapedRecipe.height() > gridDimensions) {
                              return rejectRequest(request);
                           }
                        } else {
                           GeyserShapelessRecipe shapelessRecipe = (GeyserShapelessRecipe)recipe;
                           ingredients = shapelessRecipe.ingredients();
                           recipeWidth = gridDimensions;
                           output = shapelessRecipe.result();
                           if (ingredients.size() > gridSize) {
                              return rejectRequest(request);
                           }
                        }
                        break label173;
                     case CRAFT_CREATIVE:
                     case SWAP:
                     case DROP:
                     case CRAFT_NON_IMPLEMENTED_DEPRECATED:
                     default:
                        return rejectRequest(request);
                     case TAKE:
                     case PLACE:
                        TransferItemStackRequestAction transferAction = (TransferItemStackRequestAction)action;
                        if (craftState != InventoryTranslator.CraftState.INGREDIENTS && craftState != InventoryTranslator.CraftState.TRANSFER) {
                           return rejectRequest(request);
                        }

                        craftState = InventoryTranslator.CraftState.TRANSFER;
                        if (transferAction.getSource().getContainerName().getContainer() != ContainerSlotType.CREATED_OUTPUT) {
                           return rejectRequest(request);
                        }

                        if (transferAction.getCount() <= 0) {
                           return rejectRequest(request);
                        }

                        int javaSlot = this.bedrockSlotToJava(transferAction.getDestination());
                        if (isCursor(transferAction.getDestination())) {
                           if (timesCrafted > 1) {
                              int tempSlot = findTempSlot(plan, GeyserItemStack.from(session, output), true);
                              if (tempSlot == -1) {
                                 return rejectRequest(request);
                              }
                           }
                        } else {
                           if (inventory.getItem(javaSlot).getAmount() != consumedSlots.get(javaSlot)) {
                              break label173;
                           }

                           prioritySlot = this.bedrockSlotToJava(transferAction.getDestination());
                        }
                        break;
                     case CONSUME:
                        ConsumeAction consumeAction = (ConsumeAction)action;
                        if (craftState != InventoryTranslator.CraftState.DEPRECATED && craftState != InventoryTranslator.CraftState.INGREDIENTS) {
                           return rejectRequest(request);
                        }

                        craftState = InventoryTranslator.CraftState.INGREDIENTS;
                        if (ingRemaining == 0) {
                           while (++ingredientIndex < ingredients.size()) {
                              if (!(ingredients.get(ingredientIndex) instanceof EmptySlotDisplay)) {
                                 ingRemaining = timesCrafted;
                                 break;
                              }
                           }
                        }

                        ingRemaining -= consumeAction.getCount();
                        if (ingRemaining < 0) {
                           return rejectRequest(request);
                        }

                        int javaSlot = this.bedrockSlotToJava(consumeAction.getSource());
                        consumedSlots.merge(javaSlot, consumeAction.getCount(), Integer::sum);
                        int gridSlot = 1 + ingredientIndex + ingredientIndex / recipeWidth * (gridDimensions - recipeWidth);
                        Int2IntMap sources = ingredientMap.computeIfAbsent(gridSlot, k -> new Int2IntOpenHashMap());
                        sources.put(javaSlot, consumeAction.getCount());
                        break label173;
                     case CRAFT_RESULTS_DEPRECATED:
                        CraftResultsDeprecatedAction deprecatedCraftAction = (CraftResultsDeprecatedAction)action;
                        if (craftState != InventoryTranslator.CraftState.RECIPE_ID) {
                           return rejectRequest(request);
                        }

                        craftState = InventoryTranslator.CraftState.DEPRECATED;
                        if (deprecatedCraftAction.getResultItems().length != 1) {
                           return rejectRequest(request);
                        }

                        int resultSize = deprecatedCraftAction.getResultItems()[0].getCount();
                        timesCrafted = deprecatedCraftAction.getTimesCrafted();
                        if (resultSize <= 0 || timesCrafted <= 0) {
                           return rejectRequest(request);
                        }
                        break label173;
                  }
               }

               int maxLoopsx = Math.min(64, timesCrafted);

               for (int loopsx = 0; loopsx < maxLoopsx; loopsx++) {
                  boolean donex = true;

                  for (Int2ObjectMap.Entry<Int2IntMap> entry : ingredientMap.int2ObjectEntrySet()) {
                     Int2IntMap sources = entry.getValue();
                     if (!sources.isEmpty()) {
                        donex = false;
                        int gridSlot = entry.getIntKey();
                        if (plan.getItem(gridSlot).isEmpty()) {
                           int sourceSlot;
                           if (loopsx == 0 && sources.containsKey(prioritySlot)) {
                              sourceSlot = prioritySlot;
                           } else {
                              sourceSlot = sources.keySet().iterator().nextInt();
                           }

                           int transferAmount = sources.remove(sourceSlot);
                           this.transferSlot(plan, sourceSlot, gridSlot, transferAmount);
                        }
                     }
                  }

                  if (donex) {
                     break;
                  }

                  plan.add(Click.LEFT_SHIFT, 0, true);
               }

               inventory.setItem(0, GeyserItemStack.from(session, output), session);
               plan.execute(true);
               return acceptRequest(request, this.makeContainerEntries(session, inventory, plan.getAffectedSlots()));
            }

            done++;
         }
      }
   }

   protected ItemStackResponse translateCreativeRequest(GeyserSession session, Type inventory, ItemStackRequest request) {
      return rejectRequest(request);
   }

   private void transferSlot(ClickPlan plan, int sourceSlot, int destSlot, int transferAmount) {
      boolean tempSwap = !plan.getCursor().isEmpty();
      int sourceAmount = plan.getItem(sourceSlot).getAmount();
      if (transferAmount == sourceAmount) {
         plan.add(Click.LEFT, sourceSlot);
         plan.add(Click.LEFT, destSlot);
      } else {
         int halfSource = sourceAmount - sourceAmount / 2;
         int holding;
         if (!tempSwap && transferAmount <= halfSource) {
            plan.add(Click.RIGHT, sourceSlot);
            holding = halfSource;
         } else {
            plan.add(Click.LEFT, sourceSlot);
            holding = sourceAmount;
         }

         if (!tempSwap && transferAmount > holding / 2) {
            for (int i = 0; i < holding - transferAmount; i++) {
               plan.add(Click.RIGHT, sourceSlot);
            }

            plan.add(Click.LEFT, destSlot);
         } else {
            for (int i = 0; i < transferAmount; i++) {
               plan.add(Click.RIGHT, destSlot);
            }

            plan.add(Click.LEFT, sourceSlot);
         }
      }
   }

   protected static ItemStackResponse acceptRequest(ItemStackRequest request, List<ItemStackResponseContainer> containerEntries) {
      return new ItemStackResponse(ItemStackResponseStatus.OK, request.getRequestId(), containerEntries);
   }

   protected static ItemStackResponse rejectRequest(ItemStackRequest request) {
      return rejectRequest(request, true);
   }

   protected static ItemStackResponse rejectRequest(ItemStackRequest request, boolean throwError) {
      if (throwError && GeyserImpl.getInstance().config().debugMode()) {
         new Throwable("DEBUGGING: ItemStackRequest rejected " + request.toString()).printStackTrace();
      }

      return new ItemStackResponse(ItemStackResponseStatus.ERROR, request.getRequestId(), Collections.emptyList());
   }

   protected void dumpStackRequestDetails(GeyserSession session, Type inventory, ItemStackRequestSlotData source, ItemStackRequestSlotData destination) {
      session.getGeyser().getLogger().error("Source: " + source.toString() + " Result: " + this.checkNetId(session, inventory, source));
      session.getGeyser().getLogger().error("Destination: " + destination.toString() + " Result: " + this.checkNetId(session, inventory, destination));
      session.getGeyser().getLogger().error("Geyser's record of source slot: " + inventory.getItem(this.bedrockSlotToJava(source)));
      session.getGeyser().getLogger().error("Geyser's record of destination slot: " + inventory.getItem(this.bedrockSlotToJava(destination)));
   }

   public boolean checkNetId(GeyserSession session, Type inventory, ItemStackRequestSlotData slotInfoData) {
      if (BundleInventoryTranslator.isBundle(slotInfoData)) {
         return true;
      } else {
         int netId = slotInfoData.getStackNetworkId();
         if (netId >= 0 && netId != 1) {
            GeyserItemStack currentItem = isCursor(slotInfoData)
               ? session.getPlayerInventory().getCursor()
               : inventory.getItem(this.bedrockSlotToJava(slotInfoData));
            return currentItem.getNetId() == netId;
         } else {
            return true;
         }
      }
   }

   private static int findTempSlot(ClickPlan plan, GeyserItemStack item, boolean emptyOnly, int... slotBlacklist) {
      IntSortedSet potentialSlots = new IntLinkedOpenHashSet(36);
      int hotbarOffset = plan.getInventory().getOffsetForHotbar(0);

      for (int i = hotbarOffset - 1; i >= hotbarOffset - 27; i--) {
         potentialSlots.add(i);
      }

      for (int i = hotbarOffset + 8; i >= hotbarOffset; i--) {
         potentialSlots.add(i);
      }

      for (int i : slotBlacklist) {
         potentialSlots.remove(i);
      }

      IntIterator it = potentialSlots.iterator();

      while (it.hasNext()) {
         int slot = it.nextInt();
         if (plan.isEmpty(slot)) {
            return slot;
         }
      }

      if (emptyOnly) {
         return -1;
      } else {
         it = potentialSlots.iterator();

         label47:
         while (it.hasNext()) {
            int slot = it.nextInt();
            if (!plan.canStack(slot, item)) {
               for (int blacklistedSlot : slotBlacklist) {
                  GeyserItemStack blacklistedItem = plan.getItem(blacklistedSlot);
                  if (plan.canStack(slot, blacklistedItem)) {
                     continue label47;
                  }
               }

               return slot;
            }
         }

         return -1;
      }
   }

   protected final List<ItemStackResponseContainer> makeContainerEntries(GeyserSession session, Type inventory, IntSet affectedSlots) {
      Map<ContainerSlotType, List<ItemStackResponseSlot>> containerMap = new HashMap<>();
      IntIterator it = affectedSlots.iterator();

      while (it.hasNext()) {
         int slot = it.nextInt();
         BedrockContainerSlot bedrockSlot = this.javaSlotToBedrockContainer(slot, inventory);
         List<ItemStackResponseSlot> list = containerMap.computeIfAbsent(bedrockSlot.container(), k -> new ArrayList<>());
         list.add(makeItemEntry(bedrockSlot.slot(), inventory.getItem(slot)));
      }

      List<ItemStackResponseContainer> containerEntries = new ArrayList<>();

      for (Entry<ContainerSlotType, List<ItemStackResponseSlot>> entry : containerMap.entrySet()) {
         containerEntries.add(new ItemStackResponseContainer(entry.getKey(), entry.getValue(), new FullContainerName(entry.getKey(), null)));
      }

      ItemStackResponseSlot cursorEntry = makeItemEntry(0, session.getPlayerInventory().getCursor());
      containerEntries.add(
         new ItemStackResponseContainer(ContainerSlotType.CURSOR, Collections.singletonList(cursorEntry), new FullContainerName(ContainerSlotType.CURSOR, null))
      );
      return containerEntries;
   }

   private static ItemStackResponseSlot makeItemEntry(int bedrockSlot, GeyserItemStack itemStack) {
      ItemStackResponseSlot itemEntry;
      if (!itemStack.isEmpty()) {
         int durability = 0;
         Integer damage = itemStack.getComponent(DataComponentTypes.DAMAGE);
         if (damage != null) {
            durability = ItemUtils.getCorrectBedrockDurability(itemStack.asItem(), damage);
         }

         itemEntry = new ItemStackResponseSlot((byte)bedrockSlot, (byte)bedrockSlot, (byte)itemStack.getAmount(), itemStack.getNetId(), "", durability, "");
      } else {
         itemEntry = new ItemStackResponseSlot((byte)bedrockSlot, (byte)bedrockSlot, 0, 0, "", 0, "");
      }

      return itemEntry;
   }

   protected static boolean isCursor(ItemStackRequestSlotData slotInfoData) {
      return slotInfoData.getContainerName().getContainer() == ContainerSlotType.CURSOR;
   }

   @Nullable
   public static InventoryTranslator<? extends Inventory> inventoryTranslator(@Nullable ContainerType type) {
      return type == null ? PLAYER_INVENTORY_TRANSLATOR : INVENTORY_TRANSLATORS.get(type);
   }

   @Generated
   public InventoryTranslator(final int size) {
      this.size = size;
   }

   protected static enum CraftState {
      START,
      RECIPE_ID,
      DEPRECATED,
      INGREDIENTS,
      TRANSFER,
      DONE;
   }
}
