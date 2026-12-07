package org.geysermc.geyser.session.cache.waypoint;

import java.awt.Color;
import java.util.Optional;
import java.util.UUID;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.AzimuthWaypointData;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.WaypointData;

public class AzimuthWaypoint extends GeyserWaypoint implements TickingWaypoint {
   private static final float WAYPOINT_DISTANCE = 2.1474836E9F;
   private float angle = 0.0F;

   public AzimuthWaypoint(GeyserSession session, UUID uuid, CustomWaypointStyle style, Identifier styleIdentifier, Color color, Optional<Entity> entity) {
      super(session, uuid, style, styleIdentifier, color, entity);
   }

   @Override
   public void setData(WaypointData data) {
      if (data instanceof AzimuthWaypointData var2) {
         AzimuthWaypointData var10000 = var2;

         try {
            var6 = var10000.angle();
         } catch (Throwable var5) {
            throw new MatchException(var5.toString(), var5);
         }

         float var4 = var6;
         this.angle = var4;
         this.updatePosition();
      } else {
         this.session.getGeyser().getLogger().warning("Received incorrect waypoint data " + data.getClass() + " for azimuth waypoint");
      }
   }

   @Override
   public void tick() {
      this.updatePosition();
      this.sendLocationPacket();
   }

   private void updatePosition() {
      Vector3f playerPosition = this.session.getPlayerEntity().position();
      float dx = (float)(-(Math.sin((double)this.angle) * 2.1474836E9F));
      float dz = (float)(Math.cos((double)this.angle) * 2.1474836E9F);
      this.setPosition(Vector3f.from(playerPosition.getX() + dx, playerPosition.getY(), playerPosition.getZ() + dz));
   }
}
