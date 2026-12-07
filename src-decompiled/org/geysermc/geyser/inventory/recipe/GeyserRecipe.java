package org.geysermc.geyser.inventory.recipe;

import java.util.List;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.RecipeData;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;

public interface GeyserRecipe<T extends RecipeData> {
   boolean isShaped();

   SlotDisplay result();

   List<T> asRecipeData(GeyserSession session);
}
