package org.geysermc.geyser.level.block.type;

public class BannerBlock extends Block {
   private final int dyeColor;

   public BannerBlock(String javaIdentifier, int dyeColor, Block.Builder builder) {
      super(javaIdentifier, builder);
      this.dyeColor = dyeColor;
   }

   public int dyeColor() {
      return this.dyeColor;
   }
}
