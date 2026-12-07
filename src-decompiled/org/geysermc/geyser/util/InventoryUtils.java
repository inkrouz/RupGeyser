package org.geysermc.geyser.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.inventory.MerchantContainer;
import org.geysermc.geyser.inventory.click.Click;
import org.geysermc.geyser.inventory.recipe.GeyserRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserShapedRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserShapelessRecipe;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.level.BedrockDimension;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.translator.protocol.java.inventory.JavaMerchantOffersTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.CompositeSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.DyedSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.EmptySlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemStackSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.OnlyWithComponentSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.TagSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.WithAnyPotionSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.WithRemainderSlotDisplay;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerClosePacket;
import org.jetbrains.annotations.Contract;

public class InventoryUtils {
   public static int LAST_RECIPE_NET_ID;
   public static final ItemStack REFRESH_ITEM = new ItemStack(1, 127, new DataComponents(new HashMap<>()));
   public static final long MAGIC_VIRTUAL_INVENTORY_HACK = -9876543210L;

   public static void openInventory(InventoryHolder<?> holder) {
      holder.markCurrent();
      if (holder.shouldSetPending()) {
         holder.pending(true);
         GeyserImpl.getInstance()
            .getLogger()
            .debug(
               holder.session(),
               "Inventory (%s) set pending: closing inv? %s, pending inv id? %s",
               debugInventory((InventoryHolder<? extends Inventory>)holder),
               holder.session().isClosingInventory(),
               holder.session().getPendingOrCurrentBedrockInventoryId()
            );
      } else {
         displayInventory(holder);
      }
   }

   public static void openPendingInventory(GeyserSession session) {
      InventoryHolder<?> holder = session.getInventoryHolder();
      if (holder == null) {
         session.setPendingOrCurrentBedrockInventoryId(-1);
         GeyserImpl.getInstance()
            .getLogger()
            .debug(
               session, "No pending inventory, not opening an inventory! Current inventory: %s", debugInventory((InventoryHolder<? extends Inventory>)holder)
            );
      } else if (holder.bedrockId() == session.getPendingOrCurrentBedrockInventoryId()) {
         if (!holder.pending() && holder.inventory().isDisplayed()) {
            GeyserImpl.getInstance().getLogger().debug("Container with id %s is not pending and already displayed!".formatted(holder.bedrockId()));
         } else {
            GeyserImpl.getInstance()
               .getLogger()
               .debug(session, "Attempting to open currently delayed inventory with matching bedrock id! " + holder.bedrockId());
            openAndUpdateInventory(holder);
         }
      } else {
         GeyserImpl.getInstance()
            .getLogger()
            .debug(session, "Opening current pending inventory! " + debugInventory((InventoryHolder<? extends Inventory>)holder));
         displayInventory(holder);
         if (holder.inventory() instanceof MerchantContainer merchantContainer && merchantContainer.getPendingOffersPacket() != null) {
            JavaMerchantOffersTranslator.openMerchant(session, merchantContainer.getPendingOffersPacket(), merchantContainer);
         }
      }
   }

   public static void displayInventory(InventoryHolder<?> holder) {
      if (holder.prepareInventory()) {
         holder.session().setPendingOrCurrentBedrockInventoryId(holder.bedrockId());
         if (holder.requiresOpeningDelay()) {
            holder.pending(true);
            scheduleInventoryOpen(holder.session());
            GeyserImpl.getInstance()
               .getLogger()
               .debug(holder.session(), "Queuing virtual inventory (%s)", debugInventory((InventoryHolder<? extends Inventory>)holder));
         } else {
            openAndUpdateInventory(holder);
         }
      } else {
         holder.session().setPendingOrCurrentBedrockInventoryId(-1);
         sendJavaContainerClose((InventoryHolder<? extends Inventory>)holder);
         holder.session().setInventoryHolder(null);
      }
   }

   public static void openAndUpdateInventory(InventoryHolder<?> holder) {
      holder.openInventory();
      holder.updateInventory();
   }

   public static void closeInventory(GeyserSession session, int javaId, boolean confirm) {
      InventoryHolder<?> holder = getInventory(session, javaId);
      closeInventory(session, holder, confirm);
   }

   public static void closeInventory(GeyserSession session, InventoryHolder<?> holder, boolean confirm) {
      session.getPlayerInventory().setCursor(GeyserItemStack.EMPTY, session);
      updateCursor(session);
      if (holder != null) {
         if (holder.shouldConfirmClose(confirm)) {
            session.setClosingInventory(true);
         }

         holder.closeInventory(confirm);
         session.getBundleCache().onInventoryClose(holder.inventory());
         GeyserImpl.getInstance()
            .getLogger()
            .debug(
               session,
               "Closed inventory: (java id: %s/bedrock id: %s), waiting on confirm? %s",
               holder.javaId(),
               holder.bedrockId(),
               session.isClosingInventory()
            );
      }

      session.setInventoryHolder(null);
   }

   @Nullable
   public static InventoryHolder<?> getInventory(GeyserSession session, int javaId) {
      if (javaId == 0) {
         return session.getPlayerInventoryHolder();
      } else {
         InventoryHolder<?> holder = session.getInventoryHolder();
         return holder != null && javaId == holder.javaId() ? holder : null;
      }
   }

   public static void sendJavaContainerClose(InventoryHolder<? extends Inventory> holder) {
      if (holder.inventory().shouldConfirmContainerClose()) {
         ServerboundContainerClosePacket closeWindowPacket = new ServerboundContainerClosePacket(holder.inventory().getJavaId());
         holder.session().sendDownstreamGamePacket(closeWindowPacket);
      }
   }

   @Nullable
   public static Vector3i findAvailableWorldSpace(GeyserSession session) {
      BedrockDimension dimension = session.getBedrockDimension();
      int minY = dimension.minY();
      int maxY = minY + dimension.height();
      Vector3i flatPlayerPosition = session.getPlayerEntity().bedrockPosition().toInt();
      Vector3i position = flatPlayerPosition.add(Vector3i.UP);
      if (position.getY() < minY) {
         return null;
      } else {
         if (position.getY() >= maxY || !canUseWorldSpace(session, position)) {
            position = flatPlayerPosition.down(3);
            if (position.getY() >= maxY || !canUseWorldSpace(session, position)) {
               return null;
            }
         }

         return position;
      }
   }

   private static boolean canUseWorldSpace(GeyserSession session, Vector3i position) {
      BlockState state = session.getGeyser().getWorldManager().blockAt(session, position);
      return state.block().blockEntityType() == null;
   }

   public static void updateCursor(GeyserSession session) {
      InventorySlotPacket cursorPacket = new InventorySlotPacket();
      cursorPacket.setContainerId(124);
      cursorPacket.setSlot(0);
      cursorPacket.setItem(session.getPlayerInventory().getCursor().getItemData(session));
      session.sendUpstreamPacket(cursorPacket);
   }

   public static boolean canStack(GeyserItemStack item1, GeyserItemStack item2) {
      if (GeyserImpl.getInstance().config().debugMode()) {
         canStackDebug(item1, item2);
      }

      return !item1.isEmpty() && !item2.isEmpty() ? item1.isSameItem(item2) && Objects.equals(item1.getComponents(), item2.getComponents()) : false;
   }

   private static void canStackDebug(GeyserItemStack item1, GeyserItemStack item2) {
      DataComponents components1 = item1.getComponents();
      DataComponents components2 = item2.getComponents();
      if (components1 != null && components2 != null && components1.hashCode() == components2.hashCode() && !components1.equals(components2)) {
         GeyserImpl.getInstance().getLogger().error("DEBUG: DataComponents hash collision");
         GeyserImpl.getInstance().getLogger().error("hash: " + components1.hashCode());
         GeyserImpl.getInstance().getLogger().error("components1: " + components1);
         GeyserImpl.getInstance().getLogger().error("components2: " + components2);
      }
   }

   @Contract("null -> true")
   public static boolean isEmpty(@Nullable ItemStack itemStack) {
      return itemStack == null || itemStack.getId() == Items.AIR_ID || itemStack.getAmount() <= 0;
   }

   public static IntFunction<ItemData> createUnusableSpaceBlock(String description) {
      NbtMapBuilder root = NbtMap.builder();
      NbtMapBuilder display = NbtMap.builder();
      display.putString("Name", "§r" + GeyserLocale.getLocaleStringLog("geyser.inventory.unusable_item.name"));
      display.putList("Lore", NbtType.STRING, Collections.singletonList("§r§5" + description));
      root.put("display", display.build());
      return protocolVersion -> ItemData.builder().definition(getUnusableSpaceBlockDefinition(protocolVersion)).count(1).tag(root.build()).build();
   }

   private static ItemDefinition getUnusableSpaceBlockDefinition(int protocolVersion) {
      ItemMappings mappings = Registries.ITEMS.forVersion(protocolVersion);
      String unusableSpaceBlock = GeyserImpl.getInstance().config().gameplay().unusableSpaceBlock();
      ItemDefinition itemDefinition = mappings.getDefinition(unusableSpaceBlock);
      if (itemDefinition == null) {
         GeyserImpl.getInstance().getLogger().error("Invalid value " + unusableSpaceBlock + ". Resorting to barrier block.");
         return mappings.getStoredItems().barrier().getBedrockDefinition();
      } else {
         return itemDefinition;
      }
   }

   public static IntFunction<ItemData> getUpgradeTemplate() {
      return protocolVersion -> ItemData.builder()
            .definition(Registries.ITEMS.forVersion(protocolVersion).getStoredItems().upgradeTemplate().getBedrockDefinition())
            .count(1)
            .build();
   }

   public static IntFunction<ItemData> getTotemOfUndying() {
      return protocolVersion -> ItemData.builder()
            .definition(Registries.ITEMS.forVersion(protocolVersion).getStoredItems().totem().getBedrockDefinition())
            .count(1)
            .build();
   }

   @Nullable
   public static Click getClickForHotbarSwap(int slot) {
      return switch (slot) {
         case 0 -> Click.SWAP_TO_HOTBAR_1;
         case 1 -> Click.SWAP_TO_HOTBAR_2;
         case 2 -> Click.SWAP_TO_HOTBAR_3;
         case 3 -> Click.SWAP_TO_HOTBAR_4;
         case 4 -> Click.SWAP_TO_HOTBAR_5;
         case 5 -> Click.SWAP_TO_HOTBAR_6;
         case 6 -> Click.SWAP_TO_HOTBAR_7;
         case 7 -> Click.SWAP_TO_HOTBAR_8;
         case 8 -> Click.SWAP_TO_HOTBAR_9;
         default -> null;
      };
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   public static boolean acceptsAsInput(GeyserSession session, SlotDisplay slotDisplay, GeyserItemStack itemStack) {
      if (slotDisplay instanceof EmptySlotDisplay) {
         return itemStack.isEmpty();
      } else {
         Throwable var37;
         label162:
         if (slotDisplay instanceof CompositeSlotDisplay remainderSlotDisplay) {
            CompositeSlotDisplay var10000 = remainderSlotDisplay;

            try {
               var38 = var10000.contents();
            } catch (Throwable var10) {
               var37 = var10;
               boolean var10001 = false;
               break label162;
            }

            List target = var38;
            if (target.size() == 1) {
               return acceptsAsInput(session, (SlotDisplay)target.getFirst(), itemStack);
            }

            return target.stream().anyMatch(aSlotDisplay -> acceptsAsInput(session, aSlotDisplay, itemStack));
         } else {
            if (slotDisplay instanceof WithRemainderSlotDisplay remainderSlotDisplay) {
               return acceptsAsInput(session, remainderSlotDisplay.input(), itemStack);
            }

            label160:
            if (slotDisplay instanceof ItemSlotDisplay var20) {
               ItemSlotDisplay var39 = var20;

               try {
                  var40 = var39.item();
               } catch (Throwable var11) {
                  var37 = var11;
                  boolean var56 = false;
                  break label160;
               }

               int var28 = var40;
               return itemStack.getJavaId() == var28;
            } else {
               label159:
               if (slotDisplay instanceof ItemStackSlotDisplay var21) {
                  ItemStackSlotDisplay var41 = var21;

                  try {
                     var42 = var41.itemStack();
                  } catch (Throwable var12) {
                     var37 = var12;
                     boolean var57 = false;
                     break label159;
                  }

                  ItemStack var29 = var42;
                  return itemStack.getJavaId() == var29.getId()
                     && itemStack.getAmount() >= var29.getAmount()
                     && Objects.equals(itemStack.getComponents(), var29.getDataComponentsPatch());
               } else {
                  label158:
                  if (slotDisplay instanceof TagSlotDisplay var22) {
                     TagSlotDisplay var43 = var22;

                     try {
                        var44 = var43.tag();
                     } catch (Throwable var13) {
                        var37 = var13;
                        boolean var58 = false;
                        break label158;
                     }

                     Key var30 = var44;
                     return itemStack.is(session, new Tag<>(JavaRegistries.ITEM, var30));
                  } else {
                     label157:
                     if (slotDisplay instanceof OnlyWithComponentSlotDisplay var23) {
                        OnlyWithComponentSlotDisplay var45 = var23;

                        try {
                           var46 = var45.source();
                        } catch (Throwable var15) {
                           var37 = var15;
                           boolean var59 = false;
                           break label157;
                        }

                        SlotDisplay stack = var46;
                        OnlyWithComponentSlotDisplay var47 = var23;

                        try {
                           var48 = var47.component();
                        } catch (Throwable var14) {
                           var37 = var14;
                           boolean var60 = false;
                           break label157;
                        }

                        DataComponentType var33 = var48;
                        return itemStack.has(var33) && acceptsAsInput(session, stack, itemStack);
                     } else {
                        label156:
                        if (slotDisplay instanceof DyedSlotDisplay var24) {
                           DyedSlotDisplay var49 = var24;

                           try {
                              var49.dye();
                           } catch (Throwable var17) {
                              var37 = var17;
                              boolean var61 = false;
                              break label156;
                           }

                           DyedSlotDisplay var50 = var24;

                           try {
                              var51 = var50.target();
                           } catch (Throwable var16) {
                              var37 = var16;
                              boolean var62 = false;
                              break label156;
                           }

                           SlotDisplay var34 = var51;
                           return acceptsAsInput(session, var34, itemStack);
                        } else {
                           label172: {
                              if (!(slotDisplay instanceof WithAnyPotionSlotDisplay var25)) {
                                 session.getGeyser().getLogger().warning("Unknown slot display type: " + slotDisplay);
                                 return false;
                              }

                              WithAnyPotionSlotDisplay var52 = var25;

                              try {
                                 var53 = var52.display();
                              } catch (Throwable var19) {
                                 var37 = var19;
                                 boolean var63 = false;
                                 break label172;
                              }

                              SlotDisplay var31 = var53;
                              if (!(var31 instanceof ItemStackSlotDisplay var32)) {
                                 return acceptsAsInput(session, var31, itemStack);
                              }

                              ItemStackSlotDisplay var54 = var32;

                              try {
                                 var55 = var54.itemStack();
                              } catch (Throwable var18) {
                                 var37 = var18;
                                 boolean var64 = false;
                                 break label172;
                              }

                              ItemStack clonedComponents = var55;
                              DataComponents clonedComponentsx = clonedComponents.getDataComponentsPatch() == null
                                 ? null
                                 : clonedComponents.getDataComponentsPatch().clone();
                              if (clonedComponentsx != null) {
                                 clonedComponentsx.remove(DataComponentTypes.POTION_CONTENTS);
                              }

                              ItemStack stackWithoutPotions = new ItemStack(clonedComponents.getId(), clonedComponents.getAmount(), clonedComponentsx);
                              GeyserItemStack originalWithoutPotions = itemStack.copy();
                              if (originalWithoutPotions.getComponents() != null) {
                                 originalWithoutPotions.getComponents().remove(DataComponentTypes.POTION_CONTENTS);
                              }

                              return acceptsAsInput(session, new ItemStackSlotDisplay(stackWithoutPotions), originalWithoutPotions);
                           }
                        }
                     }
                  }
               }
            }
         }

         Throwable var26 = var37;
         throw new MatchException(var26.toString(), var26);
      }
   }

   @Nullable
   public static GeyserRecipe getValidRecipe(
      final GeyserSession session,
      @Nullable final ItemStack output,
      final IntFunction<GeyserItemStack> inventoryGetter,
      final int gridDimensions,
      final int firstRow,
      final int height,
      final int firstCol,
      final int width
   ) {
      int nonAirCount = 0;

      for (int row = firstRow; row < height + firstRow; row++) {
         for (int col = firstCol; col < width + firstCol; col++) {
            if (!inventoryGetter.apply(col + row * gridDimensions + 1).isEmpty()) {
               nonAirCount++;
            }
         }
      }

      ObjectIterator var18 = session.getCraftingRecipes().values().iterator();

      GeyserRecipe recipe;
      label118:
      while (true) {
         if (!var18.hasNext()) {
            return null;
         }

         recipe = (GeyserRecipe)var18.next();
         if (recipe.isShaped()) {
            GeyserShapedRecipe shapedRecipe = (GeyserShapedRecipe)recipe;
            if (output == null || acceptsAsInput(session, shapedRecipe.result(), GeyserItemStack.from(session, output))) {
               List<SlotDisplay> ingredients = shapedRecipe.ingredients();
               if (shapedRecipe.width() == width && shapedRecipe.height() == height && width * height == ingredients.size()) {
                  if (testShapedRecipe(session, ingredients, inventoryGetter, gridDimensions, firstRow, height, firstCol, width)) {
                     break;
                  }

                  List<SlotDisplay> mirroredIngredients = new ArrayList<>(ingredients.size());

                  for (int row = 0; row < height; row++) {
                     for (int colx = 0; colx < width; colx++) {
                        int index = colx + row * width;

                        while (mirroredIngredients.size() <= index) {
                           mirroredIngredients.add(null);
                        }

                        mirroredIngredients.set(index, ingredients.get(width - 1 - colx + row * width));
                     }
                  }

                  if (!ingredients.equals(mirroredIngredients)
                     && testShapedRecipe(session, mirroredIngredients, inventoryGetter, gridDimensions, firstRow, height, firstCol, width)) {
                     break;
                  }
               }
            }
         } else {
            GeyserShapelessRecipe data = (GeyserShapelessRecipe)recipe;
            if ((output == null || acceptsAsInput(session, data.result(), GeyserItemStack.from(session, output))) && nonAirCount == data.ingredients().size()) {
               for (int i = 0; i < data.ingredients().size(); i++) {
                  SlotDisplay slotDisplay = data.ingredients().get(i);
                  boolean inventoryHasItem = false;

                  for (int row = firstRow; row < height + firstRow; row++) {
                     for (int colx = firstCol; colx < width + firstCol; colx++) {
                        GeyserItemStack geyserItemStack = inventoryGetter.apply(colx + row * gridDimensions + 1);
                        if (acceptsAsInput(session, slotDisplay, geyserItemStack)) {
                           inventoryHasItem = true;
                           break;
                        }
                     }
                  }

                  if (!inventoryHasItem) {
                     continue label118;
                  }
               }

               return recipe;
            }
         }
      }

      return recipe;
   }

   private static boolean testShapedRecipe(
      final GeyserSession session,
      final List<SlotDisplay> ingredients,
      final IntFunction<GeyserItemStack> inventoryGetter,
      final int gridDimensions,
      final int firstRow,
      final int height,
      final int firstCol,
      final int width
   ) {
      int ingredientIndex = 0;

      for (int row = firstRow; row < height + firstRow; row++) {
         for (int col = firstCol; col < width + firstCol; col++) {
            GeyserItemStack geyserItemStack = inventoryGetter.apply(col + row * gridDimensions + 1);
            SlotDisplay slotDisplay = ingredients.get(ingredientIndex++);
            if (!acceptsAsInput(session, slotDisplay, geyserItemStack)) {
               return false;
            }
         }
      }

      return true;
   }

   public static String debugInventory(@Nullable InventoryHolder<? extends Inventory> holder) {
      if (holder == null) {
         return "null";
      } else {
         Inventory inventory = holder.inventory();
         String inventoryType = inventory.getContainerType() != null ? inventory.getContainerType().name() : "null";
         return inventory.getClass().getSimpleName()
            + ": javaId="
            + inventory.getJavaId()
            + ", bedrockId="
            + inventory.getBedrockId()
            + ", size="
            + inventory.getSize()
            + ", type="
            + inventoryType
            + ", pending="
            + holder.pending()
            + ", displayed="
            + inventory.isDisplayed();
      }
   }

   public static void scheduleInventoryOpen(GeyserSession session) {
      session.sendNetworkLatencyStackPacket(-9876543210L, true, () -> {
         if (session.getPendingOrCurrentBedrockInventoryId() != -1) {
            openPendingInventory(session);
         }
      });
   }
}
