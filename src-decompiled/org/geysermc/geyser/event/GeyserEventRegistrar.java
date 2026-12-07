package org.geysermc.geyser.event;

import org.geysermc.geyser.api.event.EventRegistrar;

public record GeyserEventRegistrar(Object owner) implements EventRegistrar {
   @Override
   public String toString() {
      return "GeyserEventRegistrar{owner=" + this.owner + "}";
   }
}
