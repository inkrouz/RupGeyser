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
   regex = "_trapdoor$",
   usesParams = true,
   passDefaultBoxes = true
)
public class TrapdoorCollision extends BlockCollision {
   private final Direction facing;

   public TrapdoorCollision(BlockState state, BoundingBox[] defaultBoxes) {
      super(defaultBoxes);
      if (state.getValue(Properties.OPEN)) {
         this.facing = state.getValue(Properties.HORIZONTAL_FACING);
      } else if (state.getValue(Properties.HALF).equals("bottom")) {
         this.facing = Direction.UP;
      } else {
         this.facing = Direction.DOWN;
      }
   }

   @Override
   protected void correctPosition(GeyserSession session, int x, int y, int z, BoundingBox blockCollision, BoundingBox playerCollision, double ulpX, double ulpZ) {
      double maxPushDistance = 0.005 + (this.facing != Direction.EAST && this.facing != Direction.WEST ? ulpZ : ulpX);
      blockCollision.pushOutOfBoundingBox(playerCollision, this.facing, maxPushDistance);
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof TrapdoorCollision other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (!super.equals(o)) {
         return false;
      } else {
         Object this$facing = this.facing;
         Object other$facing = other.facing;
         return this$facing == null ? other$facing == null : this$facing.equals(other$facing);
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof TrapdoorCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      Object $facing = this.facing;
      return result * 59 + ($facing == null ? 43 : $facing.hashCode());
   }
}
