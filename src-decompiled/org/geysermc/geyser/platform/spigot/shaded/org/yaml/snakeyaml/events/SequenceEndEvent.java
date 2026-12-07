package org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.events;

import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.error.Mark;

public final class SequenceEndEvent extends CollectionEndEvent {
   public SequenceEndEvent(Mark startMark, Mark endMark) {
      super(startMark, endMark);
   }

   @Override
   public Event.ID getEventId() {
      return Event.ID.SequenceEnd;
   }
}
