package org.geysermc.geyser.level.block;

import java.util.Map;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.block.custom.component.GeometryComponent;

public class GeyserGeometryComponent implements GeometryComponent {
   private final String identifier;
   private final Map<String, String> boneVisibility;

   GeyserGeometryComponent(GeyserGeometryComponent.Builder builder) {
      this.identifier = builder.identifier;
      this.boneVisibility = builder.boneVisibility;
   }

   @NonNull
   @Override
   public String identifier() {
      return this.identifier;
   }

   @Nullable
   @Override
   public Map<String, String> boneVisibility() {
      return this.boneVisibility;
   }

   @Generated
   public GeyserGeometryComponent(final String identifier, final Map<String, String> boneVisibility) {
      this.identifier = identifier;
      this.boneVisibility = boneVisibility;
   }

   public static class Builder implements GeometryComponent.Builder {
      private String identifier;
      private Map<String, String> boneVisibility;

      public GeyserGeometryComponent.Builder identifier(@NonNull String identifier) {
         this.identifier = identifier;
         return this;
      }

      public GeyserGeometryComponent.Builder boneVisibility(@Nullable Map<String, String> boneVisibility) {
         this.boneVisibility = boneVisibility;
         return this;
      }

      @Override
      public GeometryComponent build() {
         return new GeyserGeometryComponent(this);
      }
   }
}
