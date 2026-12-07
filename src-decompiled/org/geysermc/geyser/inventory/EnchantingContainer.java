package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.cloudburstmc.protocol.bedrock.data.inventory.EnchantOptionData;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;

public class EnchantingContainer extends Container {
   private final EnchantOptionData[] enchantOptions = new EnchantOptionData[3];
   private final GeyserEnchantOption[] geyserEnchantOptions = new GeyserEnchantOption[3];

   public EnchantingContainer(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);

      for (int i = 0; i < this.geyserEnchantOptions.length; i++) {
         this.geyserEnchantOptions[i] = new GeyserEnchantOption(i);
         this.enchantOptions[i] = this.geyserEnchantOptions[i].build(null);
      }
   }

   @Generated
   public EnchantOptionData[] getEnchantOptions() {
      return this.enchantOptions;
   }

   @Generated
   public GeyserEnchantOption[] getGeyserEnchantOptions() {
      return this.geyserEnchantOptions;
   }
}
