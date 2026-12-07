package org.geysermc.geyser.translator.collision;

import lombok.Generated;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.BoundingBox;

@CollisionRemapper(
   regex = "shulker_box$"
)
public class SolidCollision extends BlockCollision {
   public SolidCollision(BlockState state) {
      super(new BoundingBox[]{new BoundingBox(0.5, 0.5, 0.5, 1.0, 1.0, 1.0)});
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof SolidCollision other)) {
         return false;
      } else {
         return !other.canEqual(this) ? false : super.equals(o);
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof SolidCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      return super.hashCode();
   }
}
