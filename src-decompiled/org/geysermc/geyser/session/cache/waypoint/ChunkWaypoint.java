package org.geysermc.geyser.session.cache.waypoint;

import java.awt.Color;
import java.util.Optional;
import java.util.UUID;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.ChunkWaypointData;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.WaypointData;

public class ChunkWaypoint extends GeyserWaypoint {
   public ChunkWaypoint(GeyserSession session, UUID uuid, CustomWaypointStyle style, Identifier styleIdentifier, Color color, Optional<Entity> entity) {
      super(session, uuid, style, styleIdentifier, color, entity);
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   @Override
   public void setData(WaypointData data) {
      if (data instanceof ChunkWaypointData var2) {
         ChunkWaypointData var10000 = var2;

         int var5;
         label27: {
            label34: {
               try {
                  var11 = var10000.chunkX();
               } catch (Throwable var7) {
                  var10 = var7;
                  boolean var10001 = false;
                  break label34;
               }

               var5 = var11;
               var10000 = var2;

               try {
                  var13 = var10000.chunkZ();
                  break label27;
               } catch (Throwable var6) {
                  var10 = var6;
                  boolean var14 = false;
               }
            }

            Throwable var8 = var10;
            throw new MatchException(var8.toString(), var8);
         }

         int var9 = var13;
         this.setPosition(Vector3f.from((float)var5 * 16.0F + 8.0F, this.session.getPlayerEntity().position().getY(), (float)var9 * 16.0F + 8.0F));
      } else {
         this.session.getGeyser().getLogger().warning("Received incorrect waypoint data " + data.getClass() + " for chunk waypoint");
      }
   }
}
