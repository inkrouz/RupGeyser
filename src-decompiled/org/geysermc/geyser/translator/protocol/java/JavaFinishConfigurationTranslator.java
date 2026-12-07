package org.geysermc.geyser.translator.protocol.java;

import java.util.ArrayList;
import java.util.List;
import org.cloudburstmc.protocol.bedrock.packet.CraftingDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Action;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Entry;
import org.geysermc.geyser.inventory.recipe.RecipeUtil;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.geyser.util.PlayerListUtils;
import org.geysermc.mcprotocollib.protocol.packet.configuration.clientbound.ClientboundFinishConfigurationPacket;

@Translator(
   packet = ClientboundFinishConfigurationPacket.class
)
public class JavaFinishConfigurationTranslator extends PacketTranslator<ClientboundFinishConfigurationPacket> {
   public void translate(GeyserSession session, ClientboundFinishConfigurationPacket packet) {
      List<Entry> entries = new ArrayList<>();
      session.getEntityCache().forEachPlayerEntity(otherPlayer -> {
         Entry entry = new Entry(otherPlayer.getTabListUuid());
         entry.setAction(Action.REMOVE);
         entries.add(entry);
      });
      if (!entries.isEmpty()) {
         PlayerListUtils.batchSendPlayerList(session, entries, Action.REMOVE);
      }

      session.getEntityCache().removeAllPlayerEntities();
      CraftingDataPacket craftingDataPacket = new CraftingDataPacket();
      craftingDataPacket.setCleanRecipes(true);
      if (GameProtocol.is26_40orHigher(session.protocolVersion())) {
         craftingDataPacket.getMultiData().addAll(RecipeUtil.CARTOGRAPHY_RECIPES);
      } else {
         craftingDataPacket.getCraftingData().addAll(RecipeUtil.CARTOGRAPHY_RECIPES);
      }

      craftingDataPacket.getPotionMixData().addAll(Registries.POTION_MIXES.forVersion(session.getUpstream().getProtocolVersion()));
      if (session.isSentSpawnPacket()) {
         session.getUpstream().sendPacket(craftingDataPacket);
         session.getLastRecipeNetId().set(InventoryUtils.LAST_RECIPE_NET_ID + 1);
         session.getCraftingRecipes().clear();
         session.getJavaToBedrockRecipeIds().clear();
         session.getSmithingRecipes().clear();
         session.setStonecutterRecipes(Int2ObjectMaps.emptyMap());
      } else {
         session.getUpstream().queuePostStartGamePacket(craftingDataPacket);
      }

      session.setCleanRecipesRequired(false);
      session.getWorldCache().resetScoreboard();
      session.getComponentCache().resolveComponents();
      session.getTrimRecipes().initializeBedrockTrimRecipes(session);
   }
}
