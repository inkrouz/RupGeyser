package org.geysermc.geyser.registry.loader;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.PotionMixData;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;

public class PotionMixRegistryLoader implements RegistryLoader<Object, Int2ObjectMap<Set<PotionMixData>>> {
   public Int2ObjectMap<Set<PotionMixData>> load(Object input) {
      Int2ObjectOpenHashMap<Set<PotionMixData>> allPotionMixes = new Int2ObjectOpenHashMap<>(Registries.ITEMS.get().size());

      for (Int2ObjectMap.Entry<ItemMappings> entry : Registries.ITEMS.get().int2ObjectEntrySet()) {
         ItemMappings mappings = entry.getValue();
         List<ItemMapping> ingredients = new ArrayList<>();
         ingredients.add(mappings.getMapping(Items.NETHER_WART));
         ingredients.add(mappings.getMapping(Items.REDSTONE));
         ingredients.add(mappings.getMapping(Items.GLOWSTONE_DUST));
         ingredients.add(mappings.getMapping(Items.FERMENTED_SPIDER_EYE));
         ingredients.add(mappings.getMapping(Items.GUNPOWDER));
         ingredients.add(mappings.getMapping(Items.DRAGON_BREATH));
         ingredients.add(mappings.getMapping(Items.SUGAR));
         ingredients.add(mappings.getMapping(Items.RABBIT_FOOT));
         ingredients.add(mappings.getMapping(Items.GLISTERING_MELON_SLICE));
         ingredients.add(mappings.getMapping(Items.SPIDER_EYE));
         ingredients.add(mappings.getMapping(Items.PUFFERFISH));
         ingredients.add(mappings.getMapping(Items.MAGMA_CREAM));
         ingredients.add(mappings.getMapping(Items.GOLDEN_CARROT));
         ingredients.add(mappings.getMapping(Items.BLAZE_POWDER));
         ingredients.add(mappings.getMapping(Items.GHAST_TEAR));
         ingredients.add(mappings.getMapping(Items.TURTLE_HELMET));
         ingredients.add(mappings.getMapping(Items.PHANTOM_MEMBRANE));
         ingredients.add(mappings.getMapping(Items.STONE));
         ingredients.add(mappings.getMapping(Items.SLIME_BLOCK));
         ingredients.add(mappings.getMapping(Items.COBWEB));
         ingredients.add(mappings.getMapping(Items.BREEZE_ROD));
         List<ItemMapping> inputs = List.of(
            mappings.getMapping(Items.POTION), mappings.getMapping(Items.SPLASH_POTION), mappings.getMapping(Items.LINGERING_POTION)
         );
         ItemMapping glassBottle = mappings.getMapping(Items.GLASS_BOTTLE);
         Set<PotionMixData> potionMixes = new HashSet<>();
         ItemMapping fillerIngredient = ingredients.getFirst();

         for (ItemMapping entryInput : inputs) {
            for (Potion potion : Potion.VALUES) {
               potionMixes.add(
                  new PotionMixData(
                     entryInput.getBedrockDefinition().getRuntimeId(),
                     potion.getBedrockId(),
                     fillerIngredient.getBedrockDefinition().getRuntimeId(),
                     fillerIngredient.getBedrockData(),
                     glassBottle.getBedrockDefinition().getRuntimeId(),
                     glassBottle.getBedrockData()
                  )
               );
            }
         }

         for (ItemMapping ingredient : ingredients) {
            potionMixes.add(
               new PotionMixData(
                  glassBottle.getBedrockDefinition().getRuntimeId(),
                  glassBottle.getBedrockData(),
                  ingredient.getBedrockDefinition().getRuntimeId(),
                  ingredient.getBedrockData(),
                  glassBottle.getBedrockDefinition().getRuntimeId(),
                  glassBottle.getBedrockData()
               )
            );
         }

         allPotionMixes.put(entry.getIntKey(), potionMixes);
      }

      allPotionMixes.trim();
      return allPotionMixes;
   }
}
