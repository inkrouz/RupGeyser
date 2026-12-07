package org.geysermc.geyser.inventory;

import java.util.List;
import lombok.Generated;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.VillagerTrade;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundMerchantOffersPacket;

public class MerchantContainer extends Container {
   private Entity villager;
   private List<VillagerTrade> villagerTrades;
   private ClientboundMerchantOffersPacket pendingOffersPacket;
   private int tradeExperience;

   public MerchantContainer(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);
   }

   public void onTradeSelected(GeyserSession session, int slot) {
      if (this.villagerTrades != null && slot >= 0 && slot < this.villagerTrades.size()) {
         VillagerTrade trade = this.villagerTrades.get(slot);
         this.setItem(2, GeyserItemStack.from(session, trade.getResult()), session);
         this.tradeExperience = this.tradeExperience + trade.getXp();
         this.villager.getMetadata().put(EntityDataTypes.TRADE_EXPERIENCE, this.tradeExperience);
         this.villager.updateBedrockMetadata();
      }
   }

   @Generated
   public void setVillager(final Entity villager) {
      this.villager = villager;
   }

   @Generated
   public void setVillagerTrades(final List<VillagerTrade> villagerTrades) {
      this.villagerTrades = villagerTrades;
   }

   @Generated
   public void setPendingOffersPacket(final ClientboundMerchantOffersPacket pendingOffersPacket) {
      this.pendingOffersPacket = pendingOffersPacket;
   }

   @Generated
   public void setTradeExperience(final int tradeExperience) {
      this.tradeExperience = tradeExperience;
   }

   @Generated
   public Entity getVillager() {
      return this.villager;
   }

   @Generated
   public ClientboundMerchantOffersPacket getPendingOffersPacket() {
      return this.pendingOffersPacket;
   }

   @Generated
   public int getTradeExperience() {
      return this.tradeExperience;
   }
}
