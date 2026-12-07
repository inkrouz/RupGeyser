package org.geysermc.geyser.inventory.updater;

import java.util.Objects;
import java.util.Map.Entry;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.AnvilContainer;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.item.BedrockEnchantment;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.enchantment.Enchantment;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.translator.inventory.InventoryTranslator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemEnchantments;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundRenameItemPacket;

public class AnvilInventoryUpdater extends InventoryUpdater {
   public static final AnvilInventoryUpdater INSTANCE = new AnvilInventoryUpdater();
   private static final int MAX_LEVEL_COST = 40;

   @Override
   public void updateInventory(InventoryTranslator<?> translator, GeyserSession session, Inventory inventory) {
      super.updateInventory(translator, session, inventory);
      AnvilContainer anvilContainer = (AnvilContainer)inventory;
      this.updateInventoryState(session, anvilContainer);
      int targetSlot = this.getTargetSlot(anvilContainer, session);

      for (int i = 0; i < translator.size; i++) {
         int bedrockSlot = translator.javaSlotToBedrock(i);
         if (bedrockSlot != 50) {
            if (i == targetSlot) {
               this.updateTargetSlot(translator, session, anvilContainer, targetSlot);
            } else {
               InventorySlotPacket slotPacket = new InventorySlotPacket();
               slotPacket.setContainerId(124);
               slotPacket.setSlot(bedrockSlot);
               slotPacket.setItem(inventory.getItem(i).getItemData(session));
               session.sendUpstreamPacket(slotPacket);
            }
         }
      }
   }

   @Override
   public boolean updateSlot(InventoryTranslator<?> translator, GeyserSession session, Inventory inventory, int javaSlot) {
      if (super.updateSlot(translator, session, inventory, javaSlot)) {
         return true;
      } else {
         AnvilContainer anvilContainer = (AnvilContainer)inventory;
         this.updateInventoryState(session, anvilContainer);
         int lastTargetSlot = anvilContainer.getLastTargetSlot();
         int targetSlot = this.getTargetSlot(anvilContainer, session);
         if (targetSlot != javaSlot) {
            InventorySlotPacket slotPacket = new InventorySlotPacket();
            slotPacket.setContainerId(124);
            slotPacket.setSlot(translator.javaSlotToBedrock(javaSlot));
            slotPacket.setItem(inventory.getItem(javaSlot).getItemData(session));
            session.sendUpstreamPacket(slotPacket);
         } else if (lastTargetSlot != javaSlot) {
            InventorySlotPacket slotPacket = new InventorySlotPacket();
            slotPacket.setContainerId(124);
            slotPacket.setSlot(translator.javaSlotToBedrock(lastTargetSlot));
            slotPacket.setItem(inventory.getItem(lastTargetSlot).getItemData(session));
            session.sendUpstreamPacket(slotPacket);
         }

         this.updateTargetSlot(translator, session, anvilContainer, targetSlot);
         return true;
      }
   }

   private void updateInventoryState(GeyserSession session, AnvilContainer anvilContainer) {
      GeyserItemStack input = anvilContainer.getInput();
      if (!input.equals(anvilContainer.getLastInput())) {
         anvilContainer.setLastInput(input.copy());
         anvilContainer.setUseJavaLevelCost(false);
         String originalName = MessageTranslator.convertToPlainText(input.getComponent(DataComponentTypes.CUSTOM_NAME), session.locale());
         ServerboundRenameItemPacket renameItemPacket = new ServerboundRenameItemPacket(originalName);
         session.sendDownstreamGamePacket(renameItemPacket);
         anvilContainer.setNewName(null);
      }

      GeyserItemStack material = anvilContainer.getMaterial();
      if (!material.equals(anvilContainer.getLastMaterial())) {
         anvilContainer.setLastMaterial(material.copy());
         anvilContainer.setUseJavaLevelCost(false);
      }
   }

   private int getTargetSlot(AnvilContainer anvilContainer, GeyserSession session) {
      GeyserItemStack input = anvilContainer.getInput();
      GeyserItemStack material = anvilContainer.getMaterial();
      if (!material.isEmpty()) {
         return !input.isEmpty() && this.isRepairing(input, material, session) ? 0 : 1;
      } else {
         return 0;
      }
   }

   private void updateTargetSlot(InventoryTranslator<?> translator, GeyserSession session, AnvilContainer anvilContainer, int slot) {
      ItemData itemData = anvilContainer.getItem(slot).getItemData(session);
      itemData = this.hijackRepairCost(session, anvilContainer, itemData);
      if (slot != 0 || !this.isRenaming(session, anvilContainer, true)) {
         anvilContainer.setLastTargetSlot(slot);
         InventorySlotPacket slotPacket = new InventorySlotPacket();
         slotPacket.setContainerId(124);
         slotPacket.setSlot(translator.javaSlotToBedrock(slot));
         slotPacket.setItem(itemData);
         session.sendUpstreamPacket(slotPacket);
      }
   }

   private ItemData hijackRepairCost(GeyserSession session, AnvilContainer anvilContainer, ItemData itemData) {
      if (itemData.isNull()) {
         return itemData;
      } else {
         int newRepairCost;
         if (anvilContainer.isUseJavaLevelCost()) {
            newRepairCost = anvilContainer.getJavaLevelCost();
         } else {
            newRepairCost = this.calcLevelCost(session, anvilContainer, false);
         }

         int bedrockLevelCost = this.calcLevelCost(session, anvilContainer, true);
         if (bedrockLevelCost == -1) {
            return itemData;
         } else {
            newRepairCost -= bedrockLevelCost;
            if (newRepairCost == 0) {
               return itemData;
            } else {
               NbtMapBuilder tagBuilder = NbtMap.builder();
               if (itemData.getTag() != null) {
                  newRepairCost += itemData.getTag().getInt("RepairCost", 0);
                  tagBuilder.putAll(itemData.getTag());
               }

               tagBuilder.put("RepairCost", newRepairCost);
               return itemData.toBuilder().tag(tagBuilder.build()).build();
            }
         }
      }
   }

   public int calcLevelCost(GeyserSession session, AnvilContainer anvilContainer, boolean bedrock) {
      GeyserItemStack input = anvilContainer.getInput();
      GeyserItemStack material = anvilContainer.getMaterial();
      if (input.isEmpty()) {
         return 0;
      } else {
         int totalRepairCost = this.getRepairCost(input);
         int cost = 0;
         if (!material.isEmpty()) {
            totalRepairCost += this.getRepairCost(material);
            if (this.isCombining(input, material)) {
               if (input.isDamageable() && input.isSameItem(material)) {
                  cost += this.calcMergeRepairCost(input, material);
               }

               int enchantmentLevelCost = this.calcMergeEnchantmentCost(session, input, material, bedrock);
               if (enchantmentLevelCost != -1) {
                  cost += enchantmentLevelCost;
               } else if (cost == 0) {
                  return -1;
               }
            } else {
               if (!input.isDamageable() || !this.isRepairing(input, material, session)) {
                  return -1;
               }

               cost = this.calcRepairLevelCost(input, material);
               if (cost == -1) {
                  return -1;
               }
            }
         }

         int totalCost = totalRepairCost + cost;
         if (this.isRenaming(session, anvilContainer, bedrock)) {
            if (cost == 0 && ++totalCost >= 40) {
               totalCost = 39;
            }
         }

         return totalCost;
      }
   }

   private int calcRepairLevelCost(GeyserItemStack input, GeyserItemStack material) {
      int newDamage = this.getDamage(input);
      int unitRepair = Math.min(newDamage, input.asItem().defaultMaxDamage() / 4);
      if (unitRepair <= 0) {
         return -1;
      } else {
         for (int i = 0; i < material.getAmount(); i++) {
            newDamage -= unitRepair;
            unitRepair = Math.min(newDamage, input.asItem().defaultMaxDamage() / 4);
            if (unitRepair <= 0) {
               return i + 1;
            }
         }

         return material.getAmount();
      }
   }

   private int calcMergeRepairCost(GeyserItemStack input, GeyserItemStack material) {
      return this.getDamage(input) > 0 && this.getDamage(material) < material.asItem().defaultMaxDamage() * 112 / 100 ? 2 : 0;
   }

   private int calcMergeEnchantmentCost(GeyserSession session, GeyserItemStack input, GeyserItemStack material, boolean bedrock) {
      boolean hasCompatible = false;
      Object2IntMap<Enchantment> combinedEnchantments = this.getEnchantments(session, input);
      int cost = 0;

      for (Object2IntMap.Entry<Enchantment> entry : this.getEnchantments(session, material).object2IntEntrySet()) {
         Enchantment enchantment = entry.getKey();
         boolean canApply = this.isEnchantedBook(input) || enchantment.supportedItems().contains(session, input.asItem());

         for (Enchantment incompatible : enchantment.exclusiveSet().resolve(session)) {
            if (!incompatible.equals(enchantment) && combinedEnchantments.containsKey(incompatible)) {
               canApply = false;
               if (!bedrock) {
                  cost++;
               }
            }
         }

         if (canApply || !bedrock && session.getGameMode() == GameMode.CREATIVE) {
            int currentLevel = combinedEnchantments.getOrDefault(enchantment, 0);
            int newLevel = entry.getIntValue();
            if (newLevel == currentLevel) {
               newLevel++;
            }

            newLevel = Math.max(currentLevel, newLevel);
            if (newLevel > enchantment.maxLevel()) {
               newLevel = enchantment.maxLevel();
            }

            combinedEnchantments.put(enchantment, newLevel);
            int rarityMultiplier = enchantment.anvilCost();
            if (this.isEnchantedBook(material) && rarityMultiplier > 1) {
               rarityMultiplier /= 2;
            }

            if (bedrock) {
               if (newLevel > currentLevel) {
                  hasCompatible = true;
               }

               if (enchantment.bedrockEnchantment() == BedrockEnchantment.IMPALING) {
                  rarityMultiplier /= 2;
               } else if (enchantment.bedrockEnchantment() == null) {
                  rarityMultiplier = 0;
               }

               cost += rarityMultiplier * (newLevel - currentLevel);
            } else {
               hasCompatible = true;
               cost += rarityMultiplier * newLevel;
            }
         }
      }

      return !hasCompatible ? -1 : cost;
   }

   private Object2IntMap<Enchantment> getEnchantments(GeyserSession session, GeyserItemStack itemStack) {
      ItemEnchantments enchantmentComponent;
      if (this.isEnchantedBook(itemStack)) {
         enchantmentComponent = itemStack.getComponent(DataComponentTypes.STORED_ENCHANTMENTS);
      } else {
         enchantmentComponent = itemStack.getComponent(DataComponentTypes.ENCHANTMENTS);
      }

      if (enchantmentComponent != null) {
         Object2IntMap<Enchantment> enchantments = new Object2IntOpenHashMap<>();

         for (Entry<Integer, Integer> entry : enchantmentComponent.getEnchantments().entrySet()) {
            Enchantment enchantment = session.getRegistryCache().registry(JavaRegistries.ENCHANTMENT).byId(entry.getKey());
            if (enchantment == null) {
               GeyserImpl.getInstance().getLogger().debug("Unknown Java enchantment in anvil: " + entry.getKey());
            } else {
               enchantments.put(enchantment, entry.getValue().intValue());
            }
         }

         return enchantments;
      } else {
         return new Object2IntOpenHashMap<>();
      }
   }

   private boolean isEnchantedBook(GeyserItemStack itemStack) {
      return itemStack.is(Items.ENCHANTED_BOOK);
   }

   private boolean isCombining(GeyserItemStack input, GeyserItemStack material) {
      return this.isEnchantedBook(material) || input.isSameItem(material) && input.isDamageable();
   }

   private boolean isRepairing(GeyserItemStack input, GeyserItemStack material, GeyserSession session) {
      HolderSet repairable = input.getComponent(DataComponentTypes.REPAIRABLE);
      return repairable == null ? false : material.is(session, repairable);
   }

   private boolean isRenaming(GeyserSession session, AnvilContainer anvilContainer, boolean bedrock) {
      if (anvilContainer.getResult().isEmpty()) {
         return false;
      } else {
         Component originalName = anvilContainer.getInput().getComponent(DataComponentTypes.CUSTOM_NAME);
         if (bedrock && originalName != null && anvilContainer.getNewName() != null) {
            String legacyOriginalName = MessageTranslator.convertMessage(originalName, session.locale());
            return !legacyOriginalName.equals(anvilContainer.getNewName());
         } else {
            return !Objects.equals(originalName, anvilContainer.getResult().getComponent(DataComponentTypes.CUSTOM_NAME));
         }
      }
   }

   private int getRepairCost(GeyserItemStack itemStack) {
      return itemStack.getComponentElseGet(DataComponentTypes.REPAIR_COST, () -> 0);
   }

   private int getDamage(GeyserItemStack itemStack) {
      return itemStack.getComponentElseGet(DataComponentTypes.DAMAGE, () -> 0);
   }
}
