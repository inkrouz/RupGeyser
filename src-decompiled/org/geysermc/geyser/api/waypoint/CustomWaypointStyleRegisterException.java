package org.geysermc.geyser.api.waypoint;

import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public class CustomWaypointStyleRegisterException extends RuntimeException {
   private static final long serialVersionUID = 1L;

   @Internal
   public CustomWaypointStyleRegisterException(String message) {
      super(message);
   }
}
