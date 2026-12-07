package org.geysermc.geyser.api.waypoint;

import java.util.Objects;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.cloudburstmc.math.vector.Vector2f;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public interface CustomWaypointStyle {
   String texturePath(Identifier style, float distance);

   Vector2f textureSize(Identifier style, float distance);

   static CustomWaypointStyle.VanillaBuilder vanillaLike(@NonNegative int nearDistance, @Positive int farDistance) {
      return GeyserApi.api().provider(CustomWaypointStyle.VanillaBuilder.class, nearDistance, farDistance);
   }

   static CustomWaypointStyle.VanillaBuilder vanillaLike() {
      return vanillaLike(128, 332);
   }

   @NonExtendable
   public interface VanillaBuilder extends GenericBuilder<CustomWaypointStyle> {
      @This
      default CustomWaypointStyle.VanillaBuilder withTexture(Identifier texture) {
         Objects.requireNonNull(texture, "texture may not be null");
         return this.withTexture("ui/" + texture.namespace() + "/locator_bar_dot/" + texture.path());
      }

      @This
      CustomWaypointStyle.VanillaBuilder withTexture(String texture);

      CustomWaypointStyle build();
   }
}
