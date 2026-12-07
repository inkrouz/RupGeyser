package org.geysermc.geyser.entity.vehicle;

import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;

public interface ClientVehicle {
   VehicleComponent<?> getVehicleComponent();

   Vector3f getRiddenInput(Vector2f input);

   float getVehicleSpeed();

   boolean shouldSimulateMovement();

   default boolean canWalkOnLava() {
      return false;
   }

   default boolean canClimb() {
      return true;
   }
}
