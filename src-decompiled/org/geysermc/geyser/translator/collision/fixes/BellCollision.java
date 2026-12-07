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
   regex = "^bell$",
   passDefaultBoxes = true
)
public class BellCollision extends BlockCollision {
   private static final double MAX_PUSH_DISTANCE = 0.1875101;
   private final boolean standing;

   public BellCollision(BlockState state, BoundingBox[] boxes) {
      super(boxes);
      this.standing = state.getValue(Properties.BELL_ATTACHMENT).equals("floor");
   }

   @Override
   protected void correctPosition(GeyserSession session, int x, int y, int z, BoundingBox blockCollision, BoundingBox playerCollision, double ulpX, double ulpZ) {
      if (this.standing) {
         blockCollision.pushOutOfBoundingBox(playerCollision, Direction.UP, 0.1875101);
      }
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof BellCollision other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         return !super.equals(o) ? false : this.standing == other.standing;
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof BellCollision;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      return result * 59 + (this.standing ? 79 : 97);
   }
}
