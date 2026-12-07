package org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.events;

import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.DumperOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.error.Mark;

public final class SequenceStartEvent extends CollectionStartEvent {
   public SequenceStartEvent(String anchor, String tag, boolean implicit, Mark startMark, Mark endMark, DumperOptions.FlowStyle flowStyle) {
      super(anchor, tag, implicit, startMark, endMark, flowStyle);
   }

   @Override
   public Event.ID getEventId() {
      return Event.ID.SequenceStart;
   }
}
