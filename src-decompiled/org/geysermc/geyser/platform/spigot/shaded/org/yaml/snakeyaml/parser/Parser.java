package org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.parser;

import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.events.Event;

public interface Parser {
   boolean checkEvent(Event.ID var1);

   Event peekEvent();

   Event getEvent();
}
