package org.geysermc.geyser.item;

import java.util.function.Supplier;
import org.geysermc.geyser.item.type.Item;

public enum ArmorMaterial {
   LEATHER(() -> Items.LEATHER),
   CHAINMAIL(() -> Items.IRON_INGOT),
   IRON(() -> Items.IRON_INGOT),
   GOLD(() -> Items.GOLD_INGOT),
   DIAMOND(() -> Items.DIAMOND),
   TURTLE(() -> Items.TURTLE_SCUTE),
   NETHERITE(() -> Items.NETHERITE_INGOT),
   ARMADILLO(() -> Items.ARMADILLO_SCUTE);

   private final Supplier<Item> repairIngredient;

   private ArmorMaterial(Supplier<Item> repairIngredient) {
      this.repairIngredient = repairIngredient;
   }

   public Item getRepairIngredient() {
      return this.repairIngredient.get();
   }
}
