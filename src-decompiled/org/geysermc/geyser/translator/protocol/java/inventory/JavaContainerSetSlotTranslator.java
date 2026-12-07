package org.geysermc.geyser.translator.protocol.java.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.CraftingDataType;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapedRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTransformRecipeData;
import org.cloudburstmc.protocol.bedrock.packet.CraftingDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.inventory.recipe.GeyserShapedRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserSmithingRecipe;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.inventory.SmithingInventoryTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemStackSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundContainerSetSlotPacket;

@Translator(
   packet = ClientboundContainerSetSlotPacket.class
)
public class JavaContainerSetSlotTranslator extends PacketTranslator<ClientboundContainerSetSlotPacket> {
   public void translate(GeyserSession session, ClientboundContainerSetSlotPacket packet) {
      InventoryHolder<?> holder = InventoryUtils.getInventory(session, packet.getContainerId());
      if (holder != null) {
         Inventory inventory = holder.inventory();
         int slot = packet.getSlot();
         if (slot >= 0 && slot < inventory.getSize()) {
            if (holder.translator() instanceof SmithingInventoryTranslator) {
               updateSmithingTableOutput(slot, packet.getItem(), holder);
            } else {
               updateCraftingGrid(slot, packet.getItem(), (InventoryHolder<? extends Inventory>)holder);
            }

            GeyserItemStack newItem = GeyserItemStack.from(session, packet.getItem());
            session.getBundleCache().initialize(newItem);
            holder.inventory().setItem(slot, newItem, session);
            holder.updateSlot(slot);
            int stateId = packet.getStateId();
            session.setEmulatePost1_16Logic(stateId > 0 || stateId != inventory.getStateId());
            inventory.setStateId(stateId);
         } else {
            GeyserLogger logger = session.getGeyser().getLogger();
            logger.warning(
               "Slot of ClientboundContainerSetSlotPacket sent to "
                  + session.bedrockUsername()
                  + " is out of bounds! Was: "
                  + slot
                  + " for container: "
                  + packet.getContainerId()
            );
            if (logger.isDebug()) {
               logger.debug(packet.toString());
               logger.debug(inventory.toString());
            }
         }
      }
   }

   private static void updateCraftingGrid(int slot, ItemStack item, InventoryHolder<? extends Inventory> holder) {
      if (slot == 0) {
         int gridSize = holder.translator().getGridSize();
         if (gridSize != -1) {
            GeyserSession session = holder.session();
            if (session.getContainerOutputFuture() != null) {
               session.getContainerOutputFuture().cancel(false);
            }

            if (!InventoryUtils.isEmpty(item)) {
               session.setContainerOutputFuture(
                  session.scheduleInEventLoop(
                     () -> {
                        int offset = gridSize == 4 ? 28 : 32;
                        int gridDimensions = gridSize == 4 ? 2 : 3;
                        int firstRow = -1;
                        int height = -1;
                        int firstCol = -1;
                        int width = -1;

                        for (int row = 0; row < gridDimensions; row++) {
                           for (int col = 0; col < gridDimensions; col++) {
                              if (!holder.inventory().getItem(col + row * gridDimensions + 1).isEmpty()) {
                                 if (firstRow == -1) {
                                    firstRow = row;
                                    firstCol = col;
                                 } else {
                                    firstCol = Math.min(firstCol, col);
                                 }

                                 height = Math.max(height, row);
                                 width = Math.max(width, col);
                              }
                           }
                        }

                        if (firstRow != -1) {
                           height += -firstRow + 1;
                           width += -firstCol + 1;
                           if (InventoryUtils.getValidRecipe(session, item, holder.inventory()::getItem, gridDimensions, firstRow, height, firstCol, width)
                              == null) {
                              int newRecipeId = session.getLastRecipeNetId().incrementAndGet();
                              ItemData[] ingredients = new ItemData[height * width];
                              List<SlotDisplay> javaIngredients = new ArrayList<>(height * width);
                              int index = 0;

                              for (int row = firstRow; row < height + firstRow; row++) {
                                 for (int colx = firstCol; colx < width + firstCol; colx++) {
                                    GeyserItemStack geyserItemStack = holder.inventory().getItem(colx + row * gridDimensions + 1);
                                    ingredients[index] = geyserItemStack.getItemData(session);
                                    javaIngredients.add(geyserItemStack.asIngredient());
                                    InventorySlotPacket slotPacket = new InventorySlotPacket();
                                    slotPacket.setContainerId(124);
                                    slotPacket.setSlot(colx + row * gridDimensions + offset);
                                    slotPacket.setItem(ItemData.AIR);
                                    session.sendUpstreamPacket(slotPacket);
                                    index++;
                                 }
                              }

                              GeyserShapedRecipe geyserRecipe = new GeyserShapedRecipe(
                                 ThreadLocalRandom.current().nextInt(), newRecipeId, width, height, javaIngredients, new ItemStackSlotDisplay(item)
                              );
                              session.getCraftingRecipes().put(newRecipeId, geyserRecipe);
                              CraftingDataPacket craftPacket = new CraftingDataPacket();
                              ShapedRecipeData data = geyserRecipe.asRecipeData(session).getFirst();
                              if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
                                 if (!data.getType().equals(CraftingDataType.SHAPED)) {
                                    throw new IllegalStateException("Unexpected value: " + data);
                                 }

                                 craftPacket.getShapedData().add(data);
                              } else {
                                 craftPacket.getCraftingData().add(data);
                              }

                              session.sendUpstreamPacket(craftPacket);
                              index = 0;

                              for (int row = firstRow; row < height + firstRow; row++) {
                                 for (int colx = firstCol; colx < width + firstCol; colx++) {
                                    InventorySlotPacket slotPacket = new InventorySlotPacket();
                                    slotPacket.setContainerId(124);
                                    slotPacket.setSlot(colx + row * gridDimensions + offset);
                                    slotPacket.setItem(ingredients[index]);
                                    session.sendUpstreamPacket(slotPacket);
                                    index++;
                                 }
                              }
                           }
                        }
                     },
                     150L,
                     TimeUnit.MILLISECONDS
                  )
               );
            }
         }
      }
   }

   static void updateSmithingTableOutput(int slot, ItemStack output, InventoryHolder<?> holder) {
      if (slot == 3) {
         GeyserSession session = holder.session();
         if (session.getContainerOutputFuture() != null) {
            session.getContainerOutputFuture().cancel(false);
         }

         if (!InventoryUtils.isEmpty(output)) {
            Inventory inventory = holder.inventory();
            session.setContainerOutputFuture(
               session.scheduleInEventLoop(
                  () -> {
                     GeyserItemStack template = inventory.getItem(0);
                     if (template.is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)) {
                        GeyserItemStack input = inventory.getItem(1);
                        GeyserItemStack material = inventory.getItem(2);
                        GeyserItemStack geyserOutput = GeyserItemStack.from(session, output);

                        for (GeyserSmithingRecipe recipe : session.getSmithingRecipes()) {
                           if (InventoryUtils.acceptsAsInput(session, recipe.result(), geyserOutput)
                              && InventoryUtils.acceptsAsInput(session, recipe.base(), input)
                              && InventoryUtils.acceptsAsInput(session, recipe.addition(), material)
                              && InventoryUtils.acceptsAsInput(session, recipe.template(), template)) {
                              return;
                           }
                        }

                        GeyserSmithingRecipe geyserRecipe = new GeyserSmithingRecipe(
                           ThreadLocalRandom.current().nextInt(),
                           session.getLastRecipeNetId().incrementAndGet(),
                           template.asIngredient(),
                           input.asIngredient(),
                           material.asIngredient(),
                           new ItemStackSlotDisplay(output)
                        );
                        session.getSmithingRecipes().add(geyserRecipe);
                        CraftingDataPacket craftPacket = new CraftingDataPacket();
                        SmithingTransformRecipeData data = geyserRecipe.asRecipeData(session).getFirst();
                        if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
                           if (!data.getType().equals(CraftingDataType.SMITHING_TRANSFORM)) {
                              throw new IllegalStateException("Unexpected value: " + data);
                           }

                           craftPacket.getSmithingTransformData().add(data);
                        } else {
                           craftPacket.getCraftingData().add(data);
                        }

                        session.sendUpstreamPacket(craftPacket);
                        InventorySlotPacket slotPacket = new InventorySlotPacket();
                        slotPacket.setContainerId(124);
                        slotPacket.setSlot(holder.translator().javaSlotToBedrock(2));
                        slotPacket.setItem(ItemData.AIR);
                        session.sendUpstreamPacket(slotPacket);
                        holder.updateSlot(2);
                     }
                  },
                  150L,
                  TimeUnit.MILLISECONDS
               )
            );
         }
      }
   }
}
