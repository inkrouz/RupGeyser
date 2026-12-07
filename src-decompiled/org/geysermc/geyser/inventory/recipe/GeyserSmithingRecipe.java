package org.geysermc.geyser.inventory.recipe;

import java.util.ArrayList;
import java.util.List;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTransformRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Pair;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.SmithingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;

public record GeyserSmithingRecipe(int id, int netId, SlotDisplay template, SlotDisplay base, SlotDisplay addition, SlotDisplay result)
   implements GeyserRecipe<SmithingTransformRecipeData> {
   public GeyserSmithingRecipe(int id, int netId, SmithingRecipeDisplay display) {
      this(id, netId, display.template(), display.base(), display.addition(), display.result());
   }

   @Override
   public boolean isShaped() {
      return false;
   }

   @Override
   public List<SmithingTransformRecipeData> asRecipeData(GeyserSession session) {
      Pair<Item, ItemData> output = RecipeUtil.translateToOutput(session, this.result);
      if (output == null) {
         return List.of();
      } else {
         List<ItemDescriptorWithCount> bases = RecipeUtil.translateToInput(session, this.base);
         List<ItemDescriptorWithCount> templates = RecipeUtil.translateToInput(session, this.template);
         List<ItemDescriptorWithCount> additions = RecipeUtil.translateToInput(session, this.addition);
         if (bases != null && templates != null && additions != null) {
            List<SmithingTransformRecipeData> recipeData = new ArrayList<>();
            int i = 0;

            for (ItemDescriptorWithCount template : templates) {
               for (ItemDescriptorWithCount base : bases) {
                  for (ItemDescriptorWithCount addition : additions) {
                     recipeData.add(
                        SmithingTransformRecipeData.of(this.id + "_" + i, template, base, addition, output.right(), "smithing_table", this.netId + i)
                     );
                     i++;
                  }
               }
            }

            return recipeData;
         } else {
            return List.of();
         }
      }
   }
}
