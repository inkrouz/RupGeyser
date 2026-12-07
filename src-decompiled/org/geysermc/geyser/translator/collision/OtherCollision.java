package org.geysermc.geyser.translator.collision;

import lombok.Generated;
import org.geysermc.geyser.level.physics.BoundingBox;

public class OtherCollision extends BlockCollision {
   public OtherCollision(BoundingBox[] boundingBoxes) {
      super(boundingBoxes);
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof OtherCollision other)) {
         return false;
      } else {
         return !other.canEqual(this) ? false : super.equals(o);
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof OtherCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      return super.hashCode();
   }
}
