package org.geysermc.geyser.item.type;

public class DyeItem extends Item {
   private final int dyeColor;

   public DyeItem(String javaIdentifier, int dyeColor, Item.Builder builder) {
      super(javaIdentifier, builder);
      this.dyeColor = dyeColor;
   }

   public int dyeColor() {
      return this.dyeColor;
   }
}
