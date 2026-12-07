package org.geysermc.geyser.translator.protocol.java;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.RecipeUnlockingRequirement;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapelessRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTransformRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTrimRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.DefaultDescriptor;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.packet.CraftingDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.TrimDataPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.recipe.GeyserRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserShapedRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserShapelessRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserSmithingRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserStonecutterData;
import org.geysermc.geyser.inventory.recipe.RecipeUtil;
import org.geysermc.geyser.inventory.recipe.TrimRecipes;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntIterator;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.tags.GeyserHolderSet;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemStackSlotDisplay;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundUpdateRecipesPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundUpdateRecipesPacket.SelectableRecipe;

@Translator(
   packet = ClientboundUpdateRecipesPacket.class
)
public class JavaUpdateRecipesTranslator extends PacketTranslator<ClientboundUpdateRecipesPacket> {
   private static final List<String> NETHERITE_UPGRADES = List.of(
      "minecraft:netherite_sword",
      "minecraft:netherite_shovel",
      "minecraft:netherite_pickaxe",
      "minecraft:netherite_axe",
      "minecraft:netherite_hoe",
      "minecraft:netherite_helmet",
      "minecraft:netherite_chestplate",
      "minecraft:netherite_leggings",
      "minecraft:netherite_boots"
   );
   private static final Key SMITHING_BASE = MinecraftKey.key("smithing_base");
   private static final Key SMITHING_TEMPLATE = MinecraftKey.key("smithing_template");
   private static final Key SMITHING_ADDITION = MinecraftKey.key("smithing_addition");

   public void translate(GeyserSession session, ClientboundUpdateRecipesPacket packet) {
      int netId = session.getLastRecipeNetId().get();
      CraftingDataPacket craftingDataPacket = new CraftingDataPacket();
      if (session.isCleanRecipesRequired()) {
         craftingDataPacket.setCleanRecipes(true);
         if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
            craftingDataPacket.getMultiData().addAll(RecipeUtil.CARTOGRAPHY_RECIPES);
         } else {
            craftingDataPacket.getCraftingData().addAll(RecipeUtil.CARTOGRAPHY_RECIPES);
         }

         craftingDataPacket.getPotionMixData().addAll(Registries.POTION_MIXES.forVersion(session.getUpstream().getProtocolVersion()));

         for (GeyserRecipe recipe : session.getCraftingRecipes().values()) {
            if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
               if (recipe instanceof GeyserShapedRecipe shapedRecipe) {
                  craftingDataPacket.getShapedData().addAll(shapedRecipe.asRecipeData(session));
               } else if (recipe instanceof GeyserShapelessRecipe shapelessRecipe) {
                  craftingDataPacket.getShapelessData().addAll(shapelessRecipe.asRecipeData(session));
               }
            } else {
               craftingDataPacket.getCraftingData().addAll(recipe.asRecipeData(session));
            }
         }

         for (GeyserSmithingRecipe recipex : session.getSmithingRecipes()) {
            if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
               craftingDataPacket.getSmithingTransformData().addAll(recipex.asRecipeData(session));
            } else {
               craftingDataPacket.getCraftingData().addAll(recipex.asRecipeData(session));
            }
         }
      }

      session.setCleanRecipesRequired(true);
      int[] smithingBase = packet.getItemSets().get(SMITHING_BASE);
      int[] smithingTemplate = packet.getItemSets().get(SMITHING_TEMPLATE);
      int[] smithingAddition = packet.getItemSets().get(SMITHING_ADDITION);
      boolean oldSmithingTable;
      if (smithingBase != null && smithingTemplate != null && smithingAddition != null) {
         oldSmithingTable = false;
         TrimDataPacket trimDataPacket = new TrimDataPacket();
         trimDataPacket.getPatterns().addAll(session.getTrimRecipes().bedrockTrimPatterns());
         trimDataPacket.getMaterials().addAll(session.getTrimRecipes().bedrockTrimMaterials());
         session.sendUpstreamPacket(trimDataPacket);
         SmithingTrimRecipeData recipexx = SmithingTrimRecipeData.of(
            "minecraft:smithing_armor_trim", TrimRecipes.BASE, TrimRecipes.ADDITION, TrimRecipes.TEMPLATE, "smithing_table", netId++
         );
         if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
            craftingDataPacket.getSmithingTrimData().add(recipexx);
         } else {
            craftingDataPacket.getCraftingData().add(recipexx);
         }
      } else {
         oldSmithingTable = true;
         ItemMapping template = session.getItemMappings().getStoredItems().upgradeTemplate();

         for (String identifier : NETHERITE_UPGRADES) {
            SmithingTransformRecipeData recipexx = SmithingTransformRecipeData.of(
               identifier + "_smithing",
               this.getDescriptorFromId(session, template.getBedrockIdentifier()),
               this.getDescriptorFromId(session, identifier.replace("netherite", "diamond")),
               this.getDescriptorFromId(session, "minecraft:netherite_ingot"),
               ItemData.builder().definition(Objects.requireNonNull(session.getItemMappings().getDefinition(identifier))).count(1).build(),
               "smithing_table",
               netId++
            );
            if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
               craftingDataPacket.getSmithingTransformData().add(recipexx);
            } else {
               craftingDataPacket.getCraftingData().add(recipexx);
            }
         }
      }

      session.getGeyser().getLogger().debug("Using old smithing table workaround? " + oldSmithingTable);
      session.setOldSmithingTable(oldSmithingTable);
      Int2ObjectMap<List<SelectableRecipe>> rawStonecutterData = new Int2ObjectOpenHashMap<>();

      for (SelectableRecipe recipexx : packet.getStonecutterRecipes()) {
         if (!(recipexx.recipe() instanceof ItemStackSlotDisplay)) {
            session.getGeyser().getLogger().warning("Ignoring stonecutter recipe for weird output: " + recipexx);
         } else {
            IntList ingredients = GeyserHolderSet.fromHolderSet(JavaRegistries.ITEM, recipexx.input().getValues()).resolveRaw(session.getTagCache());
            IntIterator it = ingredients.iterator();

            while (it.hasNext()) {
               rawStonecutterData.computeIfAbsent(it.nextInt(), $ -> new ArrayList<>()).add(recipexx);
            }
         }
      }

      Int2ObjectMap<GeyserStonecutterData> stonecutterRecipeMap = new Int2ObjectOpenHashMap<>();

      for (Int2ObjectMap.Entry<List<SelectableRecipe>> data : rawStonecutterData.int2ObjectEntrySet()) {
         int buttonId = 0;

         for (SelectableRecipe recipexxx : data.getValue()) {
            HolderSet ingredient = recipexxx.input().getValues();
            int javaInput = data.getIntKey();
            ItemMapping mapping = session.getItemMappings().getMapping(javaInput);
            if (mapping.getJavaItem() != Items.AIR) {
               ItemDescriptorWithCount descriptor = new ItemDescriptorWithCount(
                  new DefaultDescriptor(mapping.getBedrockDefinition(), mapping.getBedrockData()), 1
               );
               ItemStack javaOutput = ((ItemStackSlotDisplay)recipexxx.recipe()).itemStack();
               ItemData output = ItemTranslator.translateToBedrock(session, javaOutput);
               if (output.isValid()) {
                  int recipeNetId = netId++;
                  UUID uuid = UUID.randomUUID();
                  ShapelessRecipeData stonecutterRecipe = ShapelessRecipeData.shapeless(
                     "stonecutter_" + javaInput + "_" + buttonId,
                     Collections.singletonList(descriptor),
                     Collections.singletonList(output),
                     uuid,
                     "stonecutter",
                     0,
                     recipeNetId,
                     RecipeUnlockingRequirement.INVALID
                  );
                  if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
                     craftingDataPacket.getShapelessData().add(stonecutterRecipe);
                  } else {
                     craftingDataPacket.getCraftingData().add(stonecutterRecipe);
                  }

                  stonecutterRecipeMap.put(recipeNetId, new GeyserStonecutterData(buttonId++, javaOutput));
               }
            }
         }
      }

      session.sendUpstreamPacket(craftingDataPacket);
      session.setStonecutterRecipes(stonecutterRecipeMap);
      session.getLastRecipeNetId().set(netId);
   }

   private ItemDescriptorWithCount getDescriptorFromId(GeyserSession session, String bedrockId) {
      ItemDefinition bedrockDefinition = session.getItemMappings().getDefinition(bedrockId);
      if (bedrockDefinition != null) {
         return ItemDescriptorWithCount.fromItem(ItemData.builder().definition(bedrockDefinition).count(1).build());
      } else {
         GeyserImpl.getInstance().getLogger().debug("Unable to find item with identifier " + bedrockId);
         return ItemDescriptorWithCount.EMPTY;
      }
   }
}
