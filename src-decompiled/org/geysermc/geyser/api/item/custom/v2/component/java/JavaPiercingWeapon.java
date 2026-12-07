package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.geysermc.geyser.api.GeyserApi;

public interface JavaPiercingWeapon {
   static JavaPiercingWeapon instance() {
      return GeyserApi.api().provider(JavaPiercingWeapon.class);
   }
}
