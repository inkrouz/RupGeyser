package org.geysermc.geyser.level.block;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.block.custom.component.MaterialInstance;

public class GeyserMaterialInstance implements MaterialInstance {
   private final String texture;
   private final String renderMethod;
   private final String tintMethod;
   private final boolean faceDimming;
   private final float ambientOcclusionExponent;
   private final boolean isotropic;

   GeyserMaterialInstance(GeyserMaterialInstance.Builder builder) {
      this.texture = builder.texture;
      this.renderMethod = builder.renderMethod;
      this.tintMethod = builder.tintMethod;
      this.faceDimming = builder.faceDimming;
      this.ambientOcclusionExponent = builder.ambientOcclusionExponent;
      this.isotropic = builder.isotropic;
   }

   @Nullable
   @Override
   public String texture() {
      return this.texture;
   }

   @Nullable
   @Override
   public String renderMethod() {
      return this.renderMethod;
   }

   @Nullable
   @Override
   public String tintMethod() {
      return this.tintMethod;
   }

   @Override
   public boolean faceDimming() {
      return this.faceDimming;
   }

   @Override
   public boolean ambientOcclusion() {
      return this.ambientOcclusionExponent > 0.0F;
   }

   @Override
   public float ambientOcclusionExponent() {
      return this.ambientOcclusionExponent;
   }

   @Override
   public boolean isotropic() {
      return this.isotropic;
   }

   @Generated
   public GeyserMaterialInstance(
      final String texture,
      final String renderMethod,
      final String tintMethod,
      final boolean faceDimming,
      final float ambientOcclusionExponent,
      final boolean isotropic
   ) {
      this.texture = texture;
      this.renderMethod = renderMethod;
      this.tintMethod = tintMethod;
      this.faceDimming = faceDimming;
      this.ambientOcclusionExponent = ambientOcclusionExponent;
      this.isotropic = isotropic;
   }

   public static class Builder implements MaterialInstance.Builder {
      private String texture;
      private String renderMethod;
      private String tintMethod;
      private boolean faceDimming;
      private float ambientOcclusionExponent;
      private boolean isotropic;

      public GeyserMaterialInstance.Builder texture(@Nullable String texture) {
         this.texture = texture;
         return this;
      }

      public GeyserMaterialInstance.Builder renderMethod(@Nullable String renderMethod) {
         this.renderMethod = renderMethod;
         return this;
      }

      public GeyserMaterialInstance.Builder tintMethod(@Nullable String tintMethod) {
         this.tintMethod = tintMethod;
         return this;
      }

      public GeyserMaterialInstance.Builder faceDimming(boolean faceDimming) {
         this.faceDimming = faceDimming;
         return this;
      }

      public GeyserMaterialInstance.Builder ambientOcclusion(boolean ambientOcclusion) {
         return this.ambientOcclusionExponent(ambientOcclusion ? 1.0F : 0.0F);
      }

      public GeyserMaterialInstance.Builder ambientOcclusionExponent(float ambientOcclusionExponent) {
         if (Float.isFinite(ambientOcclusionExponent) && !(ambientOcclusionExponent < 0.0F) && !(ambientOcclusionExponent > 10.0F)) {
            this.ambientOcclusionExponent = ambientOcclusionExponent;
            return this;
         } else {
            throw new IllegalArgumentException("Ambient occlusion exponent must be between 0.0 and 10.0 inclusive");
         }
      }

      @Override
      public MaterialInstance.Builder isotropic(boolean isotropic) {
         this.isotropic = isotropic;
         return this;
      }

      @Override
      public MaterialInstance build() {
         return new GeyserMaterialInstance(this);
      }
   }
}
