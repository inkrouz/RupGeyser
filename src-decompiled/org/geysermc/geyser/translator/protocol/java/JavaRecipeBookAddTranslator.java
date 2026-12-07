package org.geysermc.geyser.translator.protocol.java;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapedRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapelessRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTransformRecipeData;
import org.cloudburstmc.protocol.bedrock.packet.CraftingDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.UnlockedRecipesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UnlockedRecipesPacket.ActionType;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.recipe.GeyserRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserShapedRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserShapelessRecipe;
import org.geysermc.geyser.inventory.recipe.GeyserSmithingRecipe;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.FurnaceRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.RecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.RecipeDisplayEntry;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.ShapedCraftingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.ShapelessCraftingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.SmithingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SmithingTrimDemoSlotDisplay;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundRecipeBookAddPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundRecipeBookAddPacket.Entry;

@Translator(
   packet = ClientboundRecipeBookAddPacket.class
)
public class JavaRecipeBookAddTranslator extends PacketTranslator<ClientboundRecipeBookAddPacket> {
   public void translate(GeyserSession session, ClientboundRecipeBookAddPacket packet) {
      int netId = session.getLastRecipeNetId().get();
      Int2ObjectMap<List<String>> javaToBedrockRecipeIds = session.getJavaToBedrockRecipeIds();
      Int2ObjectMap<GeyserRecipe> geyserRecipes = session.getCraftingRecipes();
      CraftingDataPacket craftingDataPacket = new CraftingDataPacket();
      UnlockedRecipesPacket recipesPacket = new UnlockedRecipesPacket();
      recipesPacket.setAction(packet.isReplace() ? ActionType.INITIALLY_UNLOCKED : ActionType.NEWLY_UNLOCKED);
      Set<GeyserShapelessRecipe.FurnaceRecipeType> knownFurnaceRecipes = new HashSet<>();

      for (Entry entry : packet.getEntries()) {
         RecipeDisplayEntry contents = entry.contents();
         if (!javaToBedrockRecipeIds.containsKey(contents.id())) {
            RecipeDisplay display = contents.display();
            if (display instanceof FurnaceRecipeDisplay furnaceRecipe && GameProtocol.is26_20orHigher(session.protocolVersion())) {
               GeyserShapelessRecipe geyserRecipe = new GeyserShapelessRecipe(contents.id(), netId, furnaceRecipe, contents.category());
               knownFurnaceRecipes.add(GeyserShapelessRecipe.FurnaceRecipeType.fromCategory(contents.category()));
               List<ShapelessRecipeData> recipeData = geyserRecipe.asRecipeData(session);
               if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
                  craftingDataPacket.getShapelessData().addAll(recipeData);
               } else {
                  craftingDataPacket.getCraftingData().addAll(recipeData);
               }

               List<String> bedrockRecipeIds = new ArrayList<>();

               for (int i = 0; i < recipeData.size(); i++) {
                  String recipeId = contents.id() + "_" + i;
                  recipesPacket.getUnlockedRecipes().add(recipeId);
                  bedrockRecipeIds.add(recipeId);
                  geyserRecipes.put(netId++, geyserRecipe);
               }

               javaToBedrockRecipeIds.put(contents.id(), List.copyOf(bedrockRecipeIds));
               continue;
            }

            Objects.requireNonNull(display);
            switch (display) {
               case ShapedCraftingRecipeDisplay shapedRecipe:
                  GeyserShapedRecipe geyserRecipe = new GeyserShapedRecipe(contents.id(), netId, shapedRecipe);
                  List<ShapedRecipeData> recipeData = geyserRecipe.asRecipeData(session);
                  if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
                     craftingDataPacket.getShapedData().addAll(recipeData);
                  } else {
                     craftingDataPacket.getCraftingData().addAll(recipeData);
                  }

                  List<String> bedrockRecipeIds = new ArrayList<>();

                  for (int i = 0; i < recipeData.size(); i++) {
                     String recipeId = contents.id() + "_" + i;
                     recipesPacket.getUnlockedRecipes().add(recipeId);
                     bedrockRecipeIds.add(recipeId);
                     geyserRecipes.put(netId++, geyserRecipe);
                  }

                  javaToBedrockRecipeIds.put(contents.id(), List.copyOf(bedrockRecipeIds));
                  break;
               case ShapelessCraftingRecipeDisplay shapelessRecipe:
                  GeyserShapelessRecipe geyserRecipe = new GeyserShapelessRecipe(contents.id(), netId, shapelessRecipe);
                  List<ShapelessRecipeData> recipeData = geyserRecipe.asRecipeData(session);
                  if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
                     craftingDataPacket.getShapelessData().addAll(recipeData);
                  } else {
                     craftingDataPacket.getCraftingData().addAll(recipeData);
                  }

                  List<String> bedrockRecipeIds = new ArrayList<>();

                  for (int i = 0; i < recipeData.size(); i++) {
                     String recipeId = contents.id() + "_" + i;
                     recipesPacket.getUnlockedRecipes().add(recipeId);
                     bedrockRecipeIds.add(recipeId);
                     geyserRecipes.put(netId++, geyserRecipe);
                  }

                  javaToBedrockRecipeIds.put(contents.id(), List.copyOf(bedrockRecipeIds));
                  break;
               case SmithingRecipeDisplay smithingRecipe:
                  if (!(contents.display().result() instanceof SmithingTrimDemoSlotDisplay)) {
                     GeyserSmithingRecipe geyserRecipe = new GeyserSmithingRecipe(contents.id(), netId, smithingRecipe);
                     session.getSmithingRecipes().add(geyserRecipe);
                     List<SmithingTransformRecipeData> recipeData = geyserRecipe.asRecipeData(session);
                     if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
                        craftingDataPacket.getSmithingTransformData().addAll(recipeData);
                     } else {
                        craftingDataPacket.getCraftingData().addAll(recipeData);
                     }

                     netId += recipeData.size();
                  }
                  break;
               default:
                  GeyserImpl.getInstance().getLogger().debug("Ignoring unknown recipe display type! " + entry);
            }
         }
      }

      if (!recipesPacket.getUnlockedRecipes().isEmpty()) {
         session.sendUpstreamPacket(craftingDataPacket);
         session.sendUpstreamPacket(recipesPacket);
      }

      session.getLastRecipeNetId().set(netId);
   }
}
