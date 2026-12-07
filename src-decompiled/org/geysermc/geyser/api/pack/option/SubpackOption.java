package org.geysermc.geyser.api.pack.option;

import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.pack.ResourcePackManifest;

public interface SubpackOption extends ResourcePackOption<String> {
   static SubpackOption subpack(ResourcePackManifest.Subpack subpack) {
      return named(subpack.name());
   }

   static SubpackOption named(String subpackName) {
      return GeyserApi.api().provider(SubpackOption.class, subpackName);
   }

   static SubpackOption empty() {
      return GeyserApi.api().provider(SubpackOption.class, "");
   }
}
