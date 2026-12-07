package org.geysermc.geyser.inventory.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lombok.Generated;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.RecipeUnlockingRequirement;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapelessRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Pair;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.FurnaceRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.ShapelessCraftingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;

public record GeyserShapelessRecipe(int id, int netId, List<SlotDisplay> ingredients, SlotDisplay result, String tag)
   implements GeyserRecipe<ShapelessRecipeData> {
   public GeyserShapelessRecipe(int id, int netId, ShapelessCraftingRecipeDisplay data) {
      this(id, netId, data.ingredients(), data.result(), "crafting_table");
   }

   public GeyserShapelessRecipe(int id, int netId, FurnaceRecipeDisplay data, int category) {
      this(id, netId, List.of(data.ingredient()), data.result(), GeyserShapelessRecipe.FurnaceRecipeType.fromCategory(category).tag);
   }

   @Override
   public boolean isShaped() {
      return false;
   }

   @Override
   public List<ShapelessRecipeData> asRecipeData(GeyserSession session) {
      Pair<List<List<ItemDescriptorWithCount>>, ItemData> bedrockRecipes = RecipeUtil.combinations(session, this.result, this.ingredients);
      if (bedrockRecipes == null) {
         return List.of();
      } else {
         List<ShapelessRecipeData> recipeData = new ArrayList<>();
         ItemData output = bedrockRecipes.right();
         List<List<ItemDescriptorWithCount>> left = bedrockRecipes.left();
         int i = 0;

         for (List<ItemDescriptorWithCount> inputs : left) {
            recipeData.add(
               ShapelessRecipeData.shapeless(
                  this.id + "_" + i,
                  inputs,
                  Collections.singletonList(output),
                  UUID.randomUUID(),
                  this.tag,
                  0,
                  this.netId + i,
                  RecipeUnlockingRequirement.INVALID
               )
            );
            i++;
         }

         return recipeData;
      }
   }

   public static enum FurnaceRecipeType {
      FURNACE("furnace", 4, 5, 6),
      BLAST_FURNACE("blast_furnace", 7, 8),
      SMOKER("smoker", 9, 12);

      private final String tag;
      private final IntList categories;

      private FurnaceRecipeType(String tag, int... categories) {
         this.tag = tag;
         this.categories = IntList.of(categories);
      }

      public static GeyserShapelessRecipe.FurnaceRecipeType fromCategory(int category) {
         for (GeyserShapelessRecipe.FurnaceRecipeType type : values()) {
            if (type.categories.contains(category)) {
               return type;
            }
         }

         return FURNACE;
      }

      @Generated
      public IntList categories() {
         return this.categories;
      }
   }
}
