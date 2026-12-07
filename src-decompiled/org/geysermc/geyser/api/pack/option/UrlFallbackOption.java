package org.geysermc.geyser.api.pack.option;

import org.geysermc.geyser.api.GeyserApi;

public interface UrlFallbackOption extends ResourcePackOption<Boolean> {
   UrlFallbackOption TRUE = fallback(true);
   UrlFallbackOption FALSE = fallback(false);

   static UrlFallbackOption fallback(boolean fallback) {
      return GeyserApi.api().provider(UrlFallbackOption.class, fallback);
   }
}
