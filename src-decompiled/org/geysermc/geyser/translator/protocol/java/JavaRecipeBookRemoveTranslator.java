package org.geysermc.geyser.translator.protocol.java;

import java.util.ArrayList;
import java.util.List;
import org.cloudburstmc.protocol.bedrock.packet.UnlockedRecipesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UnlockedRecipesPacket.ActionType;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundRecipeBookRemovePacket;

@Translator(
   packet = ClientboundRecipeBookRemovePacket.class
)
public class JavaRecipeBookRemoveTranslator extends PacketTranslator<ClientboundRecipeBookRemovePacket> {
   public void translate(GeyserSession session, ClientboundRecipeBookRemovePacket packet) {
      List<String> recipes = this.getBedrockRecipes(session, packet.getRecipes());
      if (!recipes.isEmpty()) {
         UnlockedRecipesPacket recipesPacket = new UnlockedRecipesPacket();
         recipesPacket.setAction(ActionType.REMOVE_UNLOCKED);
         recipesPacket.getUnlockedRecipes().addAll(recipes);
         session.sendUpstreamPacket(recipesPacket);
      }
   }

   private List<String> getBedrockRecipes(GeyserSession session, int[] javaRecipeIds) {
      List<String> recipes = new ArrayList<>();

      for (int javaIdentifier : javaRecipeIds) {
         List<String> bedrockRecipes = session.getJavaToBedrockRecipeIds().get(javaIdentifier);
         if (bedrockRecipes != null) {
            recipes.addAll(bedrockRecipes);
         }
      }

      return recipes;
   }
}
