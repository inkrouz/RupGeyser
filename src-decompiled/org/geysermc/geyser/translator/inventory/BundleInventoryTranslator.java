package org.geysermc.geyser.translator.inventory;

import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.SwapAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.TransferItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.click.Click;
import org.geysermc.geyser.inventory.click.ClickPlan;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSets;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.BundleCache;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.geyser.util.thirdparty.Fraction;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public final class BundleInventoryTranslator {
   private static final Fraction BUNDLE_IN_BUNDLE_WEIGHT = Fraction.getFraction(1, 16);

   @Nullable
   static <T extends Inventory> ItemStackResponse handleBundle(
      GeyserSession session, InventoryTranslator<T> translator, T inventory, ItemStackRequest request, boolean sendCreativePackets
   ) {
      TransferItemStackRequestAction action = null;

      for (ItemStackRequestAction requestAction : request.getActions()) {
         if (requestAction instanceof SwapAction swapAction) {
            if (!isBundle(swapAction.getSource()) || !isBundle(swapAction.getDestination())) {
               return null;
            }
         } else {
            if (!(requestAction instanceof TransferItemStackRequestAction transferAction)) {
               return null;
            }

            boolean javaSlot = isBundle(transferAction.getSource());
            boolean bundle = isBundle(transferAction.getDestination());
            if (!javaSlot || !bundle) {
               if (!javaSlot && !bundle) {
                  return null;
               }

               action = transferAction;
            }
         }
      }

      if (action == null) {
         return null;
      } else {
         ClickPlan plan = new ClickPlan(session, translator, inventory);
         if (isBundle(action.getDestination())) {
            ItemStackRequestSlotData bundleSlotData = action.getDestination();
            ItemStackRequestSlotData inventorySlotData = action.getSource();
            int bundleId = bundleSlotData.getContainerName().getDynamicId();
            GeyserItemStack cursor = session.getPlayerInventory().getCursor();
            if (cursor.getBundleId() == bundleId) {
               List<GeyserItemStack> contents = cursor.getBundleData().contents();
               int sourceSlot = translator.bedrockSlotToJava(inventorySlotData);
               GeyserItemStack sourceItem = inventory.getItem(sourceSlot);
               if (sourceItem.isEmpty()) {
                  return InventoryTranslator.rejectRequest(request);
               }

               if (inventorySlotData.getStackNetworkId() != sourceItem.getNetId()) {
                  return InventoryTranslator.rejectRequest(request);
               }

               Fraction bundleWeight = calculateBundleWeight(contents);
               int allowedCapacity = Math.min(capacityForItemStack(bundleWeight, sourceItem), sourceItem.getAmount());
               if (action.getCount() != allowedCapacity) {
                  return InventoryTranslator.rejectRequest(request);
               }

               plan.add(Click.LEFT_BUNDLE_FROM_CURSOR, sourceSlot);
               if (sendCreativePackets) {
                  plan.executeForCreativeMode();
               } else {
                  plan.execute(false);
               }

               return InventoryTranslator.acceptRequest(request, translator.makeContainerEntries(session, inventory, IntSets.singleton(sourceSlot)));
            }

            for (int javaSlot = 0; javaSlot < inventory.getSize(); javaSlot++) {
               GeyserItemStack bundle = inventory.getItem(javaSlot);
               if (bundle.getBundleId() == bundleId) {
                  if (!translator.checkNetId(session, inventory, inventorySlotData)) {
                     return InventoryTranslator.rejectRequest(request);
                  }

                  IntSet affectedSlots = new IntOpenHashSet(2);
                  affectedSlots.add(javaSlot);
                  boolean slotIsInventory = !InventoryTranslator.isCursor(inventorySlotData);
                  int sourceSlotx;
                  if (slotIsInventory) {
                     sourceSlotx = translator.bedrockSlotToJava(inventorySlotData);
                     plan.add(Click.LEFT, sourceSlotx);
                     affectedSlots.add(sourceSlotx);
                  } else {
                     sourceSlotx = -1;
                  }

                  Fraction bundleWeightx = calculateBundleWeight(bundle.getBundleData().contents());
                  int allowedCapacityx = Math.min(capacityForItemStack(bundleWeightx, plan.getCursor()), plan.getCursor().getAmount());
                  if (action.getCount() != allowedCapacityx) {
                     return InventoryTranslator.rejectRequest(request);
                  }

                  plan.add(Click.LEFT_BUNDLE, javaSlot);
                  if (slotIsInventory && allowedCapacityx != plan.getCursor().getAmount()) {
                     plan.add(Click.LEFT, sourceSlotx);
                  }

                  if (sendCreativePackets) {
                     plan.executeForCreativeMode();
                  } else {
                     plan.execute(false);
                  }

                  return InventoryTranslator.acceptRequest(request, translator.makeContainerEntries(session, inventory, affectedSlots));
               }
            }
         } else {
            ItemStackRequestSlotData bundleSlotData = action.getSource();
            ItemStackRequestSlotData inventorySlotData = action.getDestination();
            int bundleId = bundleSlotData.getContainerName().getDynamicId();
            GeyserItemStack cursor = session.getPlayerInventory().getCursor();
            if (cursor.getBundleId() == bundleId) {
               List<GeyserItemStack> contentsx = cursor.getBundleData().contents();
               if (contentsx.isEmpty()) {
                  return InventoryTranslator.rejectRequest(request);
               }

               if (bundleSlotData.getStackNetworkId() != contentsx.getFirst().getNetId()) {
                  return InventoryTranslator.rejectRequest(request);
               }

               int destSlot = translator.bedrockSlotToJava(inventorySlotData);
               if (!inventory.getItem(destSlot).isEmpty()) {
                  return InventoryTranslator.rejectRequest(request);
               }

               plan.add(Click.RIGHT_BUNDLE, destSlot);
               if (sendCreativePackets) {
                  plan.executeForCreativeMode();
               } else {
                  plan.execute(false);
               }

               return InventoryTranslator.acceptRequest(request, translator.makeContainerEntries(session, inventory, IntSets.singleton(destSlot)));
            }

            for (int javaSlotx = 0; javaSlotx < inventory.getSize(); javaSlotx++) {
               GeyserItemStack bundle = inventory.getItem(javaSlotx);
               if (bundle.getBundleId() == bundleId) {
                  List<GeyserItemStack> contentsxx = bundle.getBundleData().contents();
                  int rawSelectedSlot = bundleSlotData.getSlot();
                  if (rawSelectedSlot >= contentsxx.size()) {
                     return InventoryTranslator.rejectRequest(request);
                  }

                  int slot = BundleCache.platformConvertSlot(contentsxx.size(), rawSelectedSlot);
                  plan.setDesiredBundleSlot(slot);
                  if (!cursor.isEmpty()) {
                     return InventoryTranslator.rejectRequest(request);
                  }

                  IntSet affectedSlotsx = new IntOpenHashSet(2);
                  affectedSlotsx.add(javaSlotx);
                  GeyserItemStack bundledItem = contentsxx.get(slot);
                  if (bundledItem.getNetId() != bundleSlotData.getStackNetworkId()) {
                     return InventoryTranslator.rejectRequest(request);
                  }

                  plan.add(Click.RIGHT_BUNDLE, javaSlotx);
                  if (!InventoryTranslator.isCursor(inventorySlotData)) {
                     int destSlotx = translator.bedrockSlotToJava(inventorySlotData);
                     GeyserItemStack existing = inventory.getItem(destSlotx);
                     if (!existing.isEmpty() && !InventoryUtils.canStack(bundledItem, existing)) {
                        return InventoryTranslator.rejectRequest(request);
                     }

                     plan.add(Click.LEFT, destSlotx);
                     affectedSlotsx.add(destSlotx);
                  }

                  if (sendCreativePackets) {
                     plan.executeForCreativeMode();
                  } else {
                     plan.execute(false);
                  }

                  return InventoryTranslator.acceptRequest(request, translator.makeContainerEntries(session, inventory, affectedSlotsx));
               }
            }
         }

         return InventoryTranslator.rejectRequest(request);
      }
   }

   public static Fraction calculateBundleWeight(List<GeyserItemStack> contents) {
      Fraction fraction = Fraction.ZERO;

      for (GeyserItemStack content : contents) {
         fraction = fraction.add(calculateWeight(content).multiplyBy(Fraction.getFraction(content.getAmount(), 1)));
      }

      return fraction;
   }

   private static Fraction calculateWeight(GeyserItemStack itemStack) {
      if (itemStack.getBundleData() != null) {
         return BUNDLE_IN_BUNDLE_WEIGHT.add(calculateBundleWeight(itemStack.getBundleData().contents()));
      } else {
         DataComponents components = itemStack.getComponents();
         if (components != null) {
            List<?> bees = components.get(DataComponentTypes.BEES);
            if (bees != null && !bees.isEmpty()) {
               return Fraction.ONE;
            }
         }

         return Fraction.getFraction(1, itemStack.getMaxStackSize());
      }
   }

   public static int capacityForItemStack(Fraction bundleWeight, GeyserItemStack itemStack) {
      Fraction inverse = Fraction.ONE.subtract(bundleWeight);
      return Math.max(inverse.divideBy(calculateWeight(itemStack)).intValue(), 0);
   }

   static boolean isBundle(ItemStackRequestSlotData slotData) {
      return slotData.getContainerName().getContainer() == ContainerSlotType.DYNAMIC_CONTAINER;
   }

   static boolean isBundle(ClickPlan plan, int slot) {
      return isBundle(plan.getItem(slot));
   }

   static boolean isBundle(GeyserItemStack stack) {
      return stack.getBundleData() != null;
   }

   private BundleInventoryTranslator() {
   }
}
