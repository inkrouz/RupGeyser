package org.geysermc.geyser.pack.option;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.pack.UrlPackCodec;
import org.geysermc.geyser.api.pack.exception.ResourcePackException;
import org.geysermc.geyser.api.pack.option.ResourcePackOption;
import org.geysermc.geyser.api.pack.option.UrlFallbackOption;

public record GeyserUrlFallbackOption(Boolean enabled) implements UrlFallbackOption {
   @NonNull
   @Override
   public ResourcePackOption.Type type() {
      return ResourcePackOption.Type.FALLBACK;
   }

   @NonNull
   public Boolean value() {
      return this.enabled;
   }

   @Override
   public void validate(@NonNull ResourcePack pack) {
      if (!(pack.codec() instanceof UrlPackCodec)) {
         throw new ResourcePackException(
            ResourcePackException.Cause.INVALID_PACK_OPTION, "The UrlFallbackOption cannot be set on resource packs not created using the url pack codec!"
         );
      }
   }
}
