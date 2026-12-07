package org.geysermc.geyser.translator.protocol.java.inventory;

import java.util.ArrayList;
import java.util.List;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.UpdateTradePacket;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.inventory.MerchantContainer;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.VillagerTrade;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.VillagerTrade.ItemCost;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundMerchantOffersPacket;

@Translator(
   packet = ClientboundMerchantOffersPacket.class
)
public class JavaMerchantOffersTranslator extends PacketTranslator<ClientboundMerchantOffersPacket> {
   public void translate(GeyserSession session, ClientboundMerchantOffersPacket packet) {
      InventoryHolder<?> holder = session.getInventoryHolder();
      if (holder != null) {
         Inventory inventory = holder.inventory();
         if (!(inventory instanceof MerchantContainer merchantInventory) || inventory.getJavaId() != packet.getContainerId()) {
            return;
         }

         if (!holder.pending()) {
            openMerchant(session, packet, merchantInventory);
         } else {
            merchantInventory.setPendingOffersPacket(packet);
         }
      }
   }

   public static void openMerchant(GeyserSession session, ClientboundMerchantOffersPacket packet, MerchantContainer merchantInventory) {
      merchantInventory.setVillagerTrades(packet.getOffers());
      merchantInventory.setTradeExperience(packet.getVillagerXp());
      Entity villager = merchantInventory.getVillager();
      if (packet.isShowProgress()) {
         villager.getMetadata().put(EntityDataTypes.TRADE_TIER, packet.getVillagerLevel() - 1);
         villager.getMetadata().put(EntityDataTypes.MAX_TRADE_TIER, 4);
      } else {
         villager.getMetadata().put(EntityDataTypes.TRADE_TIER, 0);
         villager.getMetadata().put(EntityDataTypes.MAX_TRADE_TIER, 0);
      }

      villager.getMetadata().put(EntityDataTypes.TRADE_EXPERIENCE, packet.getVillagerXp());
      villager.updateBedrockMetadata();
      UpdateTradePacket updateTradePacket = new UpdateTradePacket();
      updateTradePacket.setTradeTier(packet.getVillagerLevel() - 1);
      updateTradePacket.setContainerId((short)packet.getContainerId());
      updateTradePacket.setContainerType(ContainerType.TRADE);
      updateTradePacket.setDisplayName(merchantInventory.getTitle());
      updateTradePacket.setSize(0);
      updateTradePacket.setNewTradingUi(true);
      updateTradePacket.setUsingEconomyTrade(true);
      updateTradePacket.setPlayerUniqueEntityId(session.getPlayerEntity().geyserId());
      updateTradePacket.setTraderUniqueEntityId(villager.geyserId());
      NbtMapBuilder builder = NbtMap.builder();
      boolean addExtraTrade = packet.isShowProgress() && packet.getVillagerLevel() < 5;
      List<NbtMap> tags = new ArrayList<>(addExtraTrade ? packet.getOffers().size() + 1 : packet.getOffers().size());

      for (int i = 0; i < packet.getOffers().size(); i++) {
         VillagerTrade trade = packet.getOffers().get(i);
         NbtMapBuilder recipe = NbtMap.builder();
         recipe.putInt("netId", i + 1);
         recipe.putInt("maxUses", trade.isOutOfStock() ? 0 : trade.getMaxUses());
         recipe.putInt("traderExp", trade.getXp());
         recipe.putFloat("priceMultiplierA", trade.getPriceMultiplier());
         recipe.putFloat("priceMultiplierB", 0.0F);
         recipe.put("sell", getItemTag(session, trade.getResult()));
         recipe.putInt("buyCountA", trade.getItemCostA() != null ? Math.max(trade.getItemCostA().count(), 0) : 0);
         recipe.putInt("buyCountB", trade.getItemCostB() != null ? Math.max(trade.getItemCostB().count(), 0) : 0);
         recipe.putInt("demand", trade.getDemand());
         recipe.putInt("tier", packet.getVillagerLevel() > 0 ? packet.getVillagerLevel() - 1 : 0);
         recipe.put("buyA", getItemTag(session, toItemStack(trade.getItemCostA()), trade.getSpecialPriceDiff(), trade.getDemand(), trade.getPriceMultiplier()));
         recipe.put("buyB", getItemTag(session, toItemStack(trade.getItemCostB())));
         recipe.putInt("uses", trade.getUses());
         recipe.putByte("rewardExp", (byte)1);
         tags.add(recipe.build());
      }

      if (addExtraTrade) {
         tags.add(
            NbtMap.builder()
               .putInt("maxUses", 0)
               .putInt("traderExp", 0)
               .putFloat("priceMultiplierA", 0.0F)
               .putFloat("priceMultiplierB", 0.0F)
               .putInt("buyCountB", 0)
               .putInt("buyCountA", 0)
               .putInt("demand", 0)
               .putInt("tier", 5)
               .putInt("uses", 0)
               .putByte("rewardExp", (byte)0)
               .build()
         );
      }

      builder.putList("Recipes", NbtType.COMPOUND, tags);
      List<NbtMap> expTags = new ArrayList<>(5);
      expTags.add(NbtMap.builder().putInt("0", 0).build());
      expTags.add(NbtMap.builder().putInt("1", 10).build());
      expTags.add(NbtMap.builder().putInt("2", 70).build());
      expTags.add(NbtMap.builder().putInt("3", 150).build());
      expTags.add(NbtMap.builder().putInt("4", 250).build());
      builder.putList("TierExpRequirements", NbtType.COMPOUND, expTags);
      updateTradePacket.setOffers(builder.build());
      session.sendUpstreamPacket(updateTradePacket);
   }

   private static ItemStack toItemStack(ItemCost itemCost) {
      return itemCost == null ? null : new ItemStack(itemCost.itemId(), itemCost.count(), new DataComponents(itemCost.components()));
   }

   private static NbtMap getItemTag(GeyserSession session, ItemStack stack) {
      return InventoryUtils.isEmpty(stack) ? NbtMap.EMPTY : getItemTag(session, stack, session.getItemMappings().getMapping(stack), stack.getAmount());
   }

   private static NbtMap getItemTag(GeyserSession session, ItemStack stack, int specialPrice, int demand, float priceMultiplier) {
      if (InventoryUtils.isEmpty(stack)) {
         return NbtMap.EMPTY;
      } else {
         ItemMapping mapping = session.getItemMappings().getMapping(stack);
         int count = stack.getAmount() + (int)Math.max(Math.floor((double)((float)(stack.getAmount() * demand) * priceMultiplier)), 0.0) + specialPrice;
         count = MathUtils.constrain(count, 1, Registries.JAVA_ITEMS.get().get(stack.getId()).defaultMaxStackSize());
         return getItemTag(session, stack, mapping, count);
      }
   }

   private static NbtMap getItemTag(GeyserSession session, ItemStack stack, ItemMapping mapping, int count) {
      ItemData itemData = ItemTranslator.translateToBedrock(session, stack);
      String customIdentifier = session.getItemMappings().getCustomIdMappings().get(itemData.getDefinition().getRuntimeId());
      NbtMapBuilder builder = NbtMap.builder();
      builder.putByte("Count", (byte)count);
      builder.putShort("Damage", (short)itemData.getDamage());
      builder.putString("Name", customIdentifier != null ? customIdentifier : mapping.getBedrockIdentifier());
      if (itemData.getTag() != null) {
         NbtMap tag = itemData.getTag().toBuilder().build();
         builder.put("tag", tag);
      }

      return builder.build();
   }
}
