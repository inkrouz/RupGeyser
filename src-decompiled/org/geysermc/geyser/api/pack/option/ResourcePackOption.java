package org.geysermc.geyser.api.pack.option;

import org.geysermc.geyser.api.pack.ResourcePack;

public interface ResourcePackOption<T> {
   ResourcePackOption.Type type();

   T value();

   void validate(ResourcePack pack);

   public static enum Type {
      SUBPACK,
      PRIORITY,
      FALLBACK;
   }
}
