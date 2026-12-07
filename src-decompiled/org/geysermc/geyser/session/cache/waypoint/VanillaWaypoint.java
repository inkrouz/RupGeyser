package org.geysermc.geyser.session.cache.waypoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.cloudburstmc.math.vector.Vector2f;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;

public record VanillaWaypoint(int nearDistance, int farDistance, List<String> textures) implements CustomWaypointStyle {
   public static final Identifier VANILLA_WAYPOINT_STYLE = Identifier.of("default");
   public static final CustomWaypointStyle VANILLA_DEFAULT = new VanillaWaypoint.Builder(128, 332)
      .withTexture("ui/locator_bar_dot_0")
      .withTexture("ui/locator_bar_dot_1")
      .withTexture("ui/locator_bar_dot_2")
      .withTexture("ui/locator_bar_dot_3")
      .build();
   private static final Vector2f MEDIUM_WAYPOINT_ICON_SIZE = Vector2f.from(0.6F, 0.6F);
   private static final Vector2f SMALL_WAYPOINT_ICON_SIZE = Vector2f.from(0.2F, 0.2F);

   @Override
   public String texturePath(Identifier style, float distance) {
      if (distance < (float)this.nearDistance) {
         return this.textures.getFirst();
      } else if (distance >= (float)this.farDistance) {
         return this.textures.getLast();
      } else if (this.textures.size() == 1) {
         return this.textures.getFirst();
      } else if (this.textures.size() == 3) {
         return this.textures.get(1);
      } else {
         int index = lerpInt((distance - (float)this.nearDistance) / (float)(this.farDistance - this.nearDistance), 1, this.textures.size() - 1);
         return this.textures.get(index);
      }
   }

   @Override
   public Vector2f textureSize(Identifier style, float distance) {
      if (distance < (float)this.nearDistance) {
         return Vector2f.ONE;
      } else if (distance >= (float)this.farDistance) {
         return SMALL_WAYPOINT_ICON_SIZE;
      } else {
         int index = lerpInt((distance - (float)this.nearDistance) / (float)(this.farDistance - this.nearDistance), 1, this.textures.size() - 1);
         return index <= (this.textures.size() - 2) / 2 ? Vector2f.ONE : MEDIUM_WAYPOINT_ICON_SIZE;
      }
   }

   private static int lerpInt(float alpha1, int p0, int p1) {
      return p0 + (int)Math.floor((double)(alpha1 * (float)(p1 - p0)));
   }

   public static class Builder implements CustomWaypointStyle.VanillaBuilder {
      private final int nearDistance;
      private final int farDistance;
      private final List<String> textures = new ArrayList<>();

      public Builder(int nearDistance, int farDistance) {
         if ((float)nearDistance < 0.0F) {
            throw new IllegalArgumentException("nearDistance may not be below 0.0");
         } else if (nearDistance >= farDistance) {
            throw new IllegalArgumentException("nearDistance may not be equal or above farDistance");
         } else {
            this.nearDistance = nearDistance;
            this.farDistance = farDistance;
         }
      }

      @This
      @Override
      public CustomWaypointStyle.VanillaBuilder withTexture(String texture) {
         Objects.requireNonNull(texture, "texture may not be null");
         this.textures.add(texture);
         return this;
      }

      @Override
      public CustomWaypointStyle build() {
         if (this.textures.isEmpty()) {
            throw new IllegalArgumentException("Waypoint style must have at least one texture");
         } else {
            return new VanillaWaypoint(this.nearDistance, this.farDistance, List.copyOf(this.textures));
         }
      }
   }
}
