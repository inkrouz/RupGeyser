package org.geysermc.geyser.translator.collision.fixes;

import lombok.Generated;
import org.cloudburstmc.math.vector.Vector3d;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.translator.collision.CollisionRemapper;

@CollisionRemapper(
   regex = "^chest$",
   passDefaultBoxes = true
)
public class ChestCollision extends BlockCollision {
   public ChestCollision(BlockState state, BoundingBox[] boxes) {
      super(boxes);
   }

   @Override
   public void correctPosition(GeyserSession session, int x, int y, int z, BoundingBox playerCollision) {
      super.correctPosition(session, x, y, z, playerCollision);
      SessionPlayerEntity player = session.getPlayerEntity();
      if (player.isCollidingVertically()) {
         double collisionExpansion = 2.0E-5;
         playerCollision.setSizeY(playerCollision.getSizeY() + 2.0E-5);
         double beforeYVelocity = (double)player.getLastTickEndVelocity().getY();
         if (!(beforeYVelocity > 0.0)
            && !(playerCollision.getMin(Axis.Y) - (double)player.position().getY() > 0.0)
            && !this.checkIntersection((double)x, (double)y, (double)z, playerCollision)) {
            playerCollision.setSizeY(playerCollision.getSizeY() - 2.0E-5);
            BoundingBox previous = playerCollision.clone();
            previous.setMiddleX((double)player.position().getX());
            previous.setMiddleY((double)player.position().getY() + playerCollision.getSizeY() / 2.0);
            previous.setMiddleZ((double)player.position().getZ());
            Vector3d corrected = session.getCollisionManager().correctMovementForCollisions(Vector3d.from(0.0, beforeYVelocity, 0.0), previous, true, false);
            double yVelocity = Math.max(beforeYVelocity, corrected.getY());
            if (!(Math.abs(beforeYVelocity - yVelocity) <= 1.0E-5) && !(yVelocity > 1.0E-5)) {
               previous.translate(0.0, yVelocity, 0.0);
               playerCollision.setMiddleY(previous.getMiddleY());
            }
         } else {
            playerCollision.setSizeY(playerCollision.getSizeY() - 2.0E-5);
         }
      }
   }

   @Override
   public double pushUpForTeleport() {
      return 0.075;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ChestCollision other)) {
         return false;
      } else {
         return !other.canEqual(this) ? false : super.equals(o);
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof ChestCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      return super.hashCode();
   }
}
