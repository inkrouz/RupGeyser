package org.geysermc.geyser.session.cache.waypoint;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.LocatorBarWaypoint;
import org.cloudburstmc.protocol.bedrock.data.LocatorBarWaypoint.WorldPosition;
import org.cloudburstmc.protocol.bedrock.packet.LocatorBarPacket;
import org.cloudburstmc.protocol.bedrock.packet.LocatorBarPacket.Action;
import org.cloudburstmc.protocol.bedrock.packet.LocatorBarPacket.Payload;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.TrackedWaypoint;
import org.geysermc.mcprotocollib.protocol.data.game.level.waypoint.WaypointData;

public abstract class GeyserWaypoint {
   private static final float VANILLA_NEAR_DISTANCE_SQUARED = 16384.0F;
   private static final float VANILLA_FAR_DISTANCE_SQUARED = 110224.0F;
   protected final GeyserSession session;
   private final UUID uuid;
   private final boolean uses26_10WaypointPacket;
   private final boolean uses26_20WaypointPacket;
   private final LocatorBarWaypoint bedrockWaypoint;
   private final CustomWaypointStyle style;
   private final Identifier styleIdentifier;
   private Vector3f lastSentPosition = null;

   public GeyserWaypoint(GeyserSession session, UUID uuid, CustomWaypointStyle style, Identifier styleIdentifier, Color color, Optional<Entity> entity) {
      this.session = session;
      this.uuid = uuid;
      this.style = style;
      this.styleIdentifier = styleIdentifier;
      this.bedrockWaypoint = new LocatorBarWaypoint();
      this.uses26_10WaypointPacket = uses26_10WaypointPacket(session);
      this.uses26_20WaypointPacket = uses26_20WaypointPacket(session);
      this.bedrockWaypoint.setVisible(true);
      this.bedrockWaypoint.setColor(color);
      this.initialiseWaypointFromEntity(entity);
      this.setPosition(Vector3f.ZERO);
   }

   private void initialiseWaypointFromEntity(Optional<Entity> entity) {
      this.bedrockWaypoint.setClientPositionAuthority(entity.isPresent());
      this.bedrockWaypoint.setEntityUniqueId(entity.map(Entity::geyserId).orElse(null));
   }

   public Color color() {
      return this.bedrockWaypoint.getColor();
   }

   public void track(WaypointData data) {
      this.setData(data);
      this.sendTrackPackets(true);
   }

   private void track() {
      this.sendTrackPackets(true);
   }

   public void update(WaypointData data) {
      this.setData(data);
      this.sendLocationPacket();
   }

   public void untrack() {
      this.sendTrackPackets(false);
      this.lastSentPosition = null;
   }

   public void setEntity(Entity entity) {
      this.untrack();
      this.initialiseWaypointFromEntity(Optional.ofNullable(entity));
      this.track();
   }

   protected void setPosition(Vector3f position) {
      this.bedrockWaypoint.setWorldPosition(new WorldPosition(position, this.session.getBedrockDimension().bedrockId()));
      if (this.uses26_10WaypointPacket) {
         if (this.uses26_20WaypointPacket) {
            float distance = this.session.playerEntity().position().distance(position);
            String texture = this.style.texturePath(this.styleIdentifier, distance);
            Vector2f iconSize = this.style.textureSize(this.styleIdentifier, distance);
            if (texture == null) {
               GeyserImpl.getInstance().getLogger().warning("custom waypoint style for " + this.styleIdentifier + " returned null texture!");
               texture = "ui/locator_bar_dot_0";
            }

            if (iconSize.getX() < 0.0F || iconSize.getY() < 0.0F) {
               GeyserImpl.getInstance().getLogger().warning("custom waypoint style for " + this.styleIdentifier + " returned a negative texture size!");
               iconSize = Vector2f.ZERO;
            }

            this.bedrockWaypoint.setTexturePath("textures/" + texture);
            this.bedrockWaypoint.setIconSize(iconSize);
         } else {
            float distanceSquared = this.session.playerEntity().position().distanceSquared(position);
            this.bedrockWaypoint.setTextureId(getLegacyWaypointTexture(distanceSquared));
         }
      }
   }

   protected void sendLocationPacket() {
      Vector3f position = this.bedrockWaypoint.getWorldPosition().getPosition();
      if (this.uses26_10WaypointPacket && (this.lastSentPosition == null || position.distanceSquared(this.lastSentPosition) > 1.0F)) {
         LocatorBarPacket packet = new LocatorBarPacket();
         this.bedrockWaypoint.setUpdateFlag(1 | (this.uses26_20WaypointPacket ? 12 : 4));
         packet.setWaypoints(List.of(new Payload(Action.UPDATE, this.uuid, this.bedrockWaypoint)));
         this.session.sendUpstreamPacket(packet);
         this.lastSentPosition = position;
      }
   }

   private void sendTrackPackets(boolean add) {
      if (this.uses26_10WaypointPacket) {
         LocatorBarPacket packet = new LocatorBarPacket();
         this.bedrockWaypoint.setUpdateFlag(add ? 63 : 0);
         packet.setWaypoints(List.of(new Payload(add ? Action.ADD : Action.REMOVE, this.uuid, this.bedrockWaypoint)));
         this.session.sendUpstreamPacket(packet);
      }
   }

   public abstract void setData(WaypointData data);

   @Nullable
   public static GeyserWaypoint create(
      GeyserSession session, Optional<Entity> entity, TrackedWaypoint waypoint, Map<Identifier, CustomWaypointStyle> waypointStyles
   ) {
      UUID uuid = Optional.ofNullable(waypoint.uuid()).or(() -> Optional.ofNullable(waypoint.id()).map(UUID::fromString)).orElseThrow();
      Identifier styleIdentifier = MinecraftKey.keyToIdentifier(waypoint.icon().style());
      CustomWaypointStyle style = waypointStyles.getOrDefault(styleIdentifier, VanillaWaypoint.VANILLA_DEFAULT);
      Color color = getWaypointColor(waypoint);

      return (GeyserWaypoint)(switch (waypoint.type()) {
         case EMPTY -> null;
         case VEC3I -> new CoordinatesWaypoint(session, uuid, style, styleIdentifier, color, entity);
         case CHUNK -> new ChunkWaypoint(session, uuid, style, styleIdentifier, color, entity);
         case AZIMUTH -> new AzimuthWaypoint(session, uuid, style, styleIdentifier, color, entity);
      });
   }

   private static Color getWaypointColor(TrackedWaypoint waypoint) {
      return waypoint.icon()
         .color()
         .or(() -> Optional.ofNullable(waypoint.uuid()).map(UUID::hashCode))
         .or(() -> Optional.ofNullable(waypoint.id()).map(String::hashCode))
         .map(i -> new Color(i & 16777215))
         .orElseThrow();
   }

   public static boolean uses26_10WaypointPacket(GeyserSession session) {
      return GameProtocol.is26_10orHigher(session.protocolVersion());
   }

   public static boolean uses26_20WaypointPacket(GeyserSession session) {
      return GameProtocol.is26_20orHigher(session.protocolVersion());
   }

   private static int getLegacyWaypointTexture(float distanceSquared) {
      if (distanceSquared < 16384.0F) {
         return 2;
      } else {
         return distanceSquared >= 110224.0F ? 5 : (int)(3.0 + Math.floor((double)((distanceSquared - 16384.0F) / 93840.0F * 2.0F)));
      }
   }
}
