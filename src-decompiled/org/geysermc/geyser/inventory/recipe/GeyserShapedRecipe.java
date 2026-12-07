package org.geysermc.geyser.inventory.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.RecipeUnlockingRequirement;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapedRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Pair;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.ShapedCraftingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;

public record GeyserShapedRecipe(int id, int netId, int width, int height, List<SlotDisplay> ingredients, SlotDisplay result)
   implements GeyserRecipe<ShapedRecipeData> {
   public GeyserShapedRecipe(int id, int netId, ShapedCraftingRecipeDisplay data) {
      this(id, netId, data.width(), data.height(), data.ingredients(), data.result());
   }

   @Override
   public boolean isShaped() {
      return true;
   }

   @Override
   public List<ShapedRecipeData> asRecipeData(GeyserSession session) {
      Pair<List<List<ItemDescriptorWithCount>>, ItemData> bedrockRecipes = RecipeUtil.combinations(session, this.result, this.ingredients);
      if (bedrockRecipes == null) {
         return List.of();
      } else {
         List<ShapedRecipeData> recipeData = new ArrayList<>();
         ItemData output = bedrockRecipes.right();
         List<List<ItemDescriptorWithCount>> left = bedrockRecipes.left();
         int i = 0;

         for (List<ItemDescriptorWithCount> inputs : left) {
            recipeData.add(
               ShapedRecipeData.shaped(
                  this.id + "_" + i,
                  this.width,
                  this.height,
                  inputs,
                  Collections.singletonList(output),
                  UUID.randomUUID(),
                  "crafting_table",
                  0,
                  this.netId + i,
                  true,
                  RecipeUnlockingRequirement.INVALID
               )
            );
            i++;
         }

         return recipeData;
      }
   }
}
