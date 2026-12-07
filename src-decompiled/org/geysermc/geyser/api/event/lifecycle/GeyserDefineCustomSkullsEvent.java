package org.geysermc.geyser.api.event.lifecycle;

import org.geysermc.event.Event;

public abstract class GeyserDefineCustomSkullsEvent implements Event {
   public abstract void register(String texture, GeyserDefineCustomSkullsEvent.SkullTextureType type);

   public static enum SkullTextureType {
      USERNAME,
      UUID,
      PROFILE,
      SKIN_HASH;
   }
}
