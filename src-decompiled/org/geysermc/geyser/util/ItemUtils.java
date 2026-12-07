package org.geysermc.geyser.util;

import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.item.BedrockEnchantment;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.enchantment.Enchantment;
import org.geysermc.geyser.item.enchantment.EnchantmentComponent;
import org.geysermc.geyser.item.type.FishingRodItem;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemEnchantments;

public final class ItemUtils {
   @Deprecated
   public static int getEnchantmentLevel(GeyserSession session, @Nullable DataComponents components, BedrockEnchantment bedrockEnchantment) {
      if (components == null) {
         return 0;
      } else {
         ItemEnchantments enchantmentData = components.get(DataComponentTypes.ENCHANTMENTS);
         if (enchantmentData == null) {
            return 0;
         } else {
            for (Entry<Integer, Integer> entry : enchantmentData.getEnchantments().entrySet()) {
               Enchantment enchantment = session.getRegistryCache().registry(JavaRegistries.ENCHANTMENT).byId(entry.getKey());
               if (enchantment.bedrockEnchantment() == bedrockEnchantment) {
                  return entry.getValue();
               }
            }

            return 0;
         }
      }
   }

   public static boolean hasEffect(GeyserSession session, @Nullable GeyserItemStack itemStack, EnchantmentComponent component) {
      if (itemStack != null && !itemStack.isEmpty()) {
         ItemEnchantments enchantmentData = itemStack.getComponent(DataComponentTypes.ENCHANTMENTS);
         if (enchantmentData == null) {
            return false;
         } else {
            for (Integer id : enchantmentData.getEnchantments().keySet()) {
               Enchantment enchantment = session.getRegistryCache().registry(JavaRegistries.ENCHANTMENT).byId(id);
               if (enchantment.effects().contains(component)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static int getCorrectBedrockDurability(Item item, int original) {
      return item == Items.FISHING_ROD ? FishingRodItem.getBedrockDamage(original) : original;
   }

   private ItemUtils() {
   }
}
