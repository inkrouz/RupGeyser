package org.geysermc.geyser.api.block.custom.component;

import org.geysermc.geyser.api.GeyserApi;
import org.jspecify.annotations.Nullable;

public interface MaterialInstance {
   @Nullable
   String texture();

   @Nullable
   String renderMethod();

   @Nullable
   String tintMethod();

   boolean faceDimming();

   @Deprecated(
      since = "2.11.3"
   )
   boolean ambientOcclusion();

   float ambientOcclusionExponent();

   boolean isotropic();

   static MaterialInstance.Builder builder() {
      return GeyserApi.api().provider(MaterialInstance.Builder.class);
   }

   public interface Builder {
      MaterialInstance.Builder texture(@Nullable String texture);

      MaterialInstance.Builder renderMethod(@Nullable String renderMethod);

      MaterialInstance.Builder tintMethod(@Nullable String tintMethod);

      MaterialInstance.Builder faceDimming(boolean faceDimming);

      @Deprecated(
         since = "2.11.3"
      )
      MaterialInstance.Builder ambientOcclusion(boolean ambientOcclusion);

      MaterialInstance.Builder ambientOcclusionExponent(float ambientOcclusionExponent);

      MaterialInstance.Builder isotropic(boolean isotropic);

      MaterialInstance build();
   }
}
