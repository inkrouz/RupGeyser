package org.geysermc.geyser.item.type;

import org.geysermc.geyser.level.block.type.Block;

public class BlockItem extends Item {
   private final boolean treatLikeBlock;

   public BlockItem(Item.Builder builder, Block block, Block... otherBlocks) {
      super(block.javaIdentifier().value(), builder);
      registerBlock(block, this);

      for (Block otherBlock : otherBlocks) {
         registerBlock(otherBlock, this);
      }

      this.treatLikeBlock = true;
   }

   public BlockItem(String javaIdentifier, Item.Builder builder, Block block, Block... otherBlocks) {
      super(javaIdentifier, builder);
      registerBlock(block, this);

      for (Block otherBlock : otherBlocks) {
         registerBlock(otherBlock, this);
      }

      this.treatLikeBlock = false;
   }

   @Override
   public String translationKey() {
      return !this.treatLikeBlock ? super.translationKey() : "block." + this.javaIdentifier.namespace() + "." + this.javaIdentifier.value();
   }
}
