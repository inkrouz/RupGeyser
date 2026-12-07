package org.geysermc.geyser.translator.collision.fixes;

import lombok.Generated;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.translator.collision.CollisionRemapper;

@CollisionRemapper(
   regex = "_door$",
   usesParams = true,
   passDefaultBoxes = true
)
public class DoorCollision extends BlockCollision {
   private final int facing;

   public DoorCollision(BlockState state, BoundingBox[] defaultBoxes) {
      super(defaultBoxes);
      Direction direction = state.getValue(Properties.HORIZONTAL_FACING);
      if (state.getValue(Properties.OPEN)) {
         direction = state.getValue(Properties.DOOR_HINGE).equals("right") ? direction.counterClockWise() : direction.clockWise();
      }
      this.facing = switch (direction) {
         case NORTH -> 1;
         case EAST -> 2;
         case SOUTH -> 3;
         case WEST -> 4;
         default -> throw new IllegalStateException();
      };
   }

   @Override
   protected void correctPosition(GeyserSession session, int x, int y, int z, BoundingBox blockCollision, BoundingBox playerCollision, double ulpX, double ulpZ) {
      switch (this.facing) {
         case 1:
            blockCollision.pushOutOfBoundingBox(playerCollision, Direction.NORTH, 0.005 + ulpZ);
            break;
         case 2:
            blockCollision.pushOutOfBoundingBox(playerCollision, Direction.EAST, 0.005 + ulpX);
            break;
         case 3:
            blockCollision.pushOutOfBoundingBox(playerCollision, Direction.SOUTH, 0.005 + ulpZ);
            break;
         case 4:
            blockCollision.pushOutOfBoundingBox(playerCollision, Direction.WEST, 0.005 + ulpX);
      }
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof DoorCollision other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         return !super.equals(o) ? false : this.facing == other.facing;
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof DoorCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      return result * 59 + this.facing;
   }
}
