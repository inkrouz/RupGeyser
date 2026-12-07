package org.geysermc.geyser.level.physics;

import org.cloudburstmc.math.vector.Vector3d;

public enum Axis {
   X,
   Y,
   Z;

   public static final Axis[] VALUES = values();

   public double choose(Vector3d vector) {
      return switch (this) {
         case X -> vector.getX();
         case Y -> vector.getY();
         case Z -> vector.getZ();
      };
   }
}
