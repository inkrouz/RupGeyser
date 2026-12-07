package org.geysermc.geyser.api.block.custom.component;

public record BoxComponent(float originX, float originY, float originZ, float sizeX, float sizeY, float sizeZ) {
   private static final BoxComponent FULL_BOX = new BoxComponent(-8.0F, 0.0F, -8.0F, 16.0F, 16.0F, 16.0F);
   private static final BoxComponent EMPTY_BOX = new BoxComponent(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

   public static BoxComponent fullBox() {
      return FULL_BOX;
   }

   public static BoxComponent emptyBox() {
      return EMPTY_BOX;
   }

   public boolean isEmpty() {
      return this.sizeX == 0.0F && this.sizeY == 0.0F && this.sizeZ == 0.0F;
   }
}
