package org.geysermc.geyser.item.enchantment;

import java.util.HashSet;
import java.util.Set;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.inventory.item.BedrockEnchantment;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.RegistryEntryContext;
import org.geysermc.geyser.session.cache.tags.GeyserHolderSet;

public record Enchantment(
   Set<EnchantmentComponent> effects,
   GeyserHolderSet<Item> supportedItems,
   int maxLevel,
   String description,
   int anvilCost,
   GeyserHolderSet<Enchantment> exclusiveSet,
   @Nullable BedrockEnchantment bedrockEnchantment
) {
   public static Enchantment read(RegistryEntryContext context) {
      NbtMap data = context.data();
      Set<EnchantmentComponent> effects = readEnchantmentComponents(data.getCompound("effects"));
      GeyserHolderSet<Item> supportedItems = context.session()
         .map(session -> GeyserHolderSet.readHolderSet(session, JavaRegistries.ITEM, data.get("supported_items")))
         .orElseGet(() -> GeyserHolderSet.empty(JavaRegistries.ITEM));
      int maxLevel = data.getInt("max_level");
      int anvilCost = data.getInt("anvil_cost");
      GeyserHolderSet<Enchantment> exclusiveSet = GeyserHolderSet.readHolderSet(JavaRegistries.ENCHANTMENT, data.get("exclusive_set"), context::getNetworkId);
      BedrockEnchantment bedrockEnchantment = BedrockEnchantment.getByJavaIdentifier(context.id().asString());
      String description = bedrockEnchantment == null ? context.deserializeDescription() : null;
      return new Enchantment(effects, supportedItems, maxLevel, description, anvilCost, exclusiveSet, bedrockEnchantment);
   }

   private static Set<EnchantmentComponent> readEnchantmentComponents(NbtMap effects) {
      Set<EnchantmentComponent> components = new HashSet<>();

      for (Entry<String, Object> entry : effects.entrySet()) {
         String var4 = entry.getKey();
         switch (var4) {
            case "minecraft:prevent_armor_change":
               components.add(EnchantmentComponent.PREVENT_ARMOR_CHANGE);
         }
      }

      return Set.copyOf(components);
   }
}
