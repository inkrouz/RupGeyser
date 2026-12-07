package org.geysermc.geyser.translator.collision.fixes;

import lombok.Generated;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.translator.collision.CollisionRemapper;

@CollisionRemapper(
   regex = "^conduit$",
   passDefaultBoxes = true
)
public class ConduitCollision extends BlockCollision {
   private static final double MAX_PUSH_DISTANCE = 0.1875101;

   public ConduitCollision(BlockState state, BoundingBox[] boxes) {
      super(boxes);
   }

   @Override
   protected void correctPosition(GeyserSession session, int x, int y, int z, BoundingBox blockCollision, BoundingBox playerCollision, double ulpX, double ulpZ) {
      blockCollision.pushOutOfBoundingBox(playerCollision, Direction.UP, 0.1875101);
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ConduitCollision other)) {
         return false;
      } else {
         return !other.canEqual(this) ? false : super.equals(o);
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof ConduitCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      return super.hashCode();
   }
}
