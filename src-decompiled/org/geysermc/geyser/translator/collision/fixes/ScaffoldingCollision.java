package org.geysermc.geyser.translator.collision.fixes;

import lombok.Generated;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.translator.collision.CollisionRemapper;

@CollisionRemapper(
   regex = "^scaffolding$",
   usesParams = true,
   passDefaultBoxes = true
)
public class ScaffoldingCollision extends BlockCollision {
   private final boolean bottom;

   public ScaffoldingCollision(BlockState state, BoundingBox[] defaultBoxes) {
      super(defaultBoxes);
      this.bottom = state.getValue(Properties.BOTTOM) && state.getValue(Properties.STABILITY_DISTANCE) != 0;
   }

   @Override
   public void correctPosition(GeyserSession session, int x, int y, int z, BoundingBox playerCollision) {
      playerCollision.setSizeY(playerCollision.getSizeY() - 0.001);
      playerCollision.setMiddleY(playerCollision.getMiddleY() + 0.002);
      boolean intersected = this.checkIntersection((double)x, (double)y, (double)z, playerCollision);
      playerCollision.setSizeY(playerCollision.getSizeY() + 0.001);
      playerCollision.setMiddleY(playerCollision.getMiddleY() - 0.002);
      boolean canStandOn = playerCollision.getMin(Axis.Y) >= (double)(y + 1) && !session.isSneaking();
      if (!canStandOn && this.bottom && playerCollision.getMin(Axis.Y) >= (double)y) {
         double distance = (double)y + 0.125 - playerCollision.getMin(Axis.Y);
         if (Math.abs(distance) < 0.12501009999990464) {
            playerCollision.translate(0.0, distance, 0.0);
         }
      }

      if (intersected) {
         session.getCollisionManager().setTouchingScaffolding(true);
         session.getCollisionManager().setOnScaffolding(true);
      } else {
         playerCollision.setSizeY(playerCollision.getSizeY() + 0.001);
         playerCollision.setMiddleY(playerCollision.getMiddleY() - 0.002);
         if (this.checkIntersection((double)x, (double)y, (double)z, playerCollision)) {
            session.getCollisionManager().setOnScaffolding(true);
         }

         playerCollision.setSizeY(playerCollision.getSizeY() - 0.001);
         playerCollision.setMiddleY(playerCollision.getMiddleY() + 0.002);
      }
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ScaffoldingCollision other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         return !super.equals(o) ? false : this.bottom == other.bottom;
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof ScaffoldingCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      return result * 59 + (this.bottom ? 79 : 97);
   }
}
