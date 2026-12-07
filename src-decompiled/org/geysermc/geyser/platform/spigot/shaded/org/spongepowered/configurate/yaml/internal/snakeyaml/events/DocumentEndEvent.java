package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.events;

import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.error.Mark;

public final class DocumentEndEvent extends Event {
   private final boolean explicit;

   public DocumentEndEvent(Mark startMark, Mark endMark, boolean explicit) {
      super(startMark, endMark);
      this.explicit = explicit;
   }

   public boolean getExplicit() {
      return this.explicit;
   }

   @Override
   public Event.ID getEventId() {
      return Event.ID.DocumentEnd;
   }
}
