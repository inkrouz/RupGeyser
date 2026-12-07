package org.geysermc.geyser.api.event;

import org.geysermc.geyser.api.GeyserApi;

public interface EventRegistrar {
   static EventRegistrar of(Object object) {
      return GeyserApi.api().provider(EventRegistrar.class, object);
   }
}
