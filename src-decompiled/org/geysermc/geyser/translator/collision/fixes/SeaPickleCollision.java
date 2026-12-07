package org.geysermc.geyser.translator.collision.fixes;

import lombok.Generated;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.translator.collision.CollisionRemapper;

@CollisionRemapper(
   regex = "^sea_pickle$",
   passDefaultBoxes = true
)
public class SeaPickleCollision extends BlockCollision {
   public SeaPickleCollision(BlockState state, BoundingBox[] boxes) {
      super(boxes);
   }

   @Override
   protected void correctPosition(GeyserSession session, int x, int y, int z, BoundingBox blockCollision, BoundingBox playerCollision, double ulpX, double ulpZ) {
      double maxY = blockCollision.getMax(Axis.Y) - (double)y;
      blockCollision.pushOutOfBoundingBox(playerCollision, Direction.UP, maxY + 1.0099999904632569E-5);
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof SeaPickleCollision other)) {
         return false;
      } else {
         return !other.canEqual(this) ? false : super.equals(o);
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof SeaPickleCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      return super.hashCode();
   }
}
