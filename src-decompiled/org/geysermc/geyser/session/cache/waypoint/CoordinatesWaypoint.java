package org.geysermc.geyser.session.cache.waypoint;

import java.awt.Color;
import java.util.Optional;
import java.util.UUID;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.Vec3iWaypointData;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.WaypointData;

public class CoordinatesWaypoint extends GeyserWaypoint {
   public CoordinatesWaypoint(GeyserSession session, UUID uuid, CustomWaypointStyle style, Identifier styleIdentifier, Color color, Optional<Entity> entity) {
      super(session, uuid, style, styleIdentifier, color, entity);
   }

   @Override
   public void setData(WaypointData data) {
      if (data instanceof Vec3iWaypointData var2) {
         Vec3iWaypointData var10000 = var2;

         try {
            var6 = var10000.vector();
         } catch (Throwable var5) {
            throw new MatchException(var5.toString(), var5);
         }

         Vector3i var4 = var6;
         this.setPosition(var4.toFloat());
      } else {
         this.session.getGeyser().getLogger().warning("Received incorrect waypoint data " + data.getClass() + " for coordinates waypoint");
      }
   }
}
