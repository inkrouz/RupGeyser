package org.geysermc.geyser.api.block.custom.component;

import java.util.Map;
import org.geysermc.geyser.api.GeyserApi;
import org.jspecify.annotations.Nullable;

public interface GeometryComponent {
   String identifier();

   @Nullable
   Map<String, String> boneVisibility();

   static GeometryComponent.Builder builder() {
      return GeyserApi.api().provider(GeometryComponent.Builder.class);
   }

   public interface Builder {
      GeometryComponent.Builder identifier(String identifier);

      GeometryComponent.Builder boneVisibility(@Nullable Map<String, String> boneVisibility);

      GeometryComponent build();
   }
}
