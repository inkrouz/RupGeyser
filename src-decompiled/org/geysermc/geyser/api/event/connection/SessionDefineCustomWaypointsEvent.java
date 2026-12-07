package org.geysermc.geyser.api.event.connection;

import java.util.Map;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public abstract class SessionDefineCustomWaypointsEvent extends ConnectionEvent {
   @Internal
   public SessionDefineCustomWaypointsEvent(GeyserConnection connection) {
      super(connection);
   }

   public abstract Map<Identifier, CustomWaypointStyle> customWaypointStyles();

   public abstract void register(Identifier identifier, CustomWaypointStyle style);
}
