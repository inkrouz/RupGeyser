package org.geysermc.geyser.session.cache.waypoint;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerLocationPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Action;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Entry;
import org.cloudburstmc.protocol.bedrock.packet.PlayerLocationPacket.Type;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.connection.SessionDefineCustomWaypointsEvent;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyleRegisterException;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.skin.SkinManager;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.TrackedWaypoint;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundTrackedWaypointPacket;

public final class WaypointCache {
   private final GeyserSession session;
   private final Map<Identifier, CustomWaypointStyle> waypointStyles;
   private final Map<String, GeyserWaypoint> waypoints = new Object2ObjectOpenHashMap<>();

   public WaypointCache(GeyserSession session) {
      this.session = session;
      final Map<Identifier, CustomWaypointStyle> styles = new Object2ObjectOpenHashMap<>();
      SessionDefineCustomWaypointsEvent event = new SessionDefineCustomWaypointsEvent(session) {
         @Override
         public Map<Identifier, CustomWaypointStyle> customWaypointStyles() {
            return Collections.unmodifiableMap(styles);
         }

         @Override
         public void register(Identifier identifier, CustomWaypointStyle style) {
            Objects.requireNonNull(identifier, "identifier may not be null");
            Objects.requireNonNull(style, "style may not be null");
            if (styles.containsKey(identifier)) {
               throw new CustomWaypointStyleRegisterException("Not registering waypoint style with identifier " + identifier + " as it was already registered");
            } else {
               styles.put(identifier, style);
            }
         }
      };
      styles.putAll((Map<? extends Identifier, ? extends CustomWaypointStyle>)Registries.WAYPOINT_STYLE_MAPPINGS.get());
      GeyserImpl.getInstance().eventBus().fire(event);
      if (!styles.containsKey(VanillaWaypoint.VANILLA_WAYPOINT_STYLE)) {
         styles.put(VanillaWaypoint.VANILLA_WAYPOINT_STYLE, VanillaWaypoint.VANILLA_DEFAULT);
      }

      this.waypointStyles = Collections.unmodifiableMap(styles);
   }

   public void handlePacket(ClientboundTrackedWaypointPacket packet) {
      switch (packet.getOperation()) {
         case TRACK:
            this.track(packet.getWaypoint());
            break;
         case UNTRACK:
            this.untrack(packet.getWaypoint());
            break;
         case UPDATE:
            this.update(packet.getWaypoint());
      }
   }

   public void addEntity(Entity entity) {
      UUID uuid = entity.uuid();
      if (uuid != null) {
         GeyserWaypoint waypoint = this.waypoints.get(uuid.toString());
         if (waypoint != null) {
            waypoint.setEntity(entity);
         }
      }
   }

   public void removeEntity(Entity entity) {
      UUID uuid = entity.uuid();
      if (uuid != null) {
         GeyserWaypoint waypoint = this.waypoints.get(uuid.toString());
         if (waypoint != null) {
            waypoint.setEntity(null);
         }
      }
   }

   public void tick() {
      for (GeyserWaypoint waypoint : this.waypoints.values()) {
         if (waypoint instanceof TickingWaypoint ticking) {
            ticking.tick();
         }
      }
   }

   private void track(TrackedWaypoint waypoint) {
      this.untrack(waypoint);
      Optional<UUID> uuid = Optional.ofNullable(waypoint.uuid());
      Optional<Entity> entity = uuid.flatMap(id -> Optional.ofNullable(this.session.getEntityCache().getEntityByUuid(id)));
      GeyserWaypoint tracked = GeyserWaypoint.create(this.session, entity, waypoint, this.waypointStyles);
      if (tracked != null) {
         tracked.track(waypoint.data());
         this.waypoints.put(waypointId(waypoint), tracked);
      }
   }

   private void update(TrackedWaypoint waypoint) {
      this.getWaypoint(waypoint).ifPresent(tracked -> tracked.update(waypoint.data()));
   }

   private void untrack(TrackedWaypoint waypoint) {
      this.getWaypoint(waypoint).ifPresent(GeyserWaypoint::untrack);
      this.waypoints.remove(waypointId(waypoint));
   }

   private Optional<GeyserWaypoint> getWaypoint(TrackedWaypoint waypoint) {
      return Optional.ofNullable(this.waypoints.get(waypointId(waypoint)));
   }

   private static String waypointId(TrackedWaypoint waypoint) {
      return Optional.ofNullable(waypoint.uuid()).map(UUID::toString).orElse(waypoint.id());
   }

   private void updatePlayerEntry(PlayerEntity player) {
      if (player.isListed()) {
         PlayerListPacket removePacket = new PlayerListPacket();
         removePacket.setAction(Action.REMOVE);
         Entry removeEntry = new Entry(player.uuid());
         removeEntry.setAction(Action.REMOVE);
         removePacket.getEntries().add(removeEntry);
         this.session.sendUpstreamPacket(removePacket);
         PlayerListPacket addPacket = new PlayerListPacket();
         addPacket.setAction(Action.ADD);
         Entry addEntry = SkinManager.buildEntryFromCachedSkin(this.session, player);
         addEntry.setAction(Action.ADD);
         addPacket.getEntries().add(addEntry);
         this.session.sendUpstreamPacket(addPacket);
      }
   }

   public void clear() {
      this.waypoints.clear();
   }

   private static void sendHidePlayerPacket(GeyserSession session, long playerId) {
      PlayerLocationPacket locationPacket = new PlayerLocationPacket();
      locationPacket.setType(Type.HIDE);
      locationPacket.setTargetEntityId(playerId);
      session.sendUpstreamPacket(locationPacket);
   }
}
