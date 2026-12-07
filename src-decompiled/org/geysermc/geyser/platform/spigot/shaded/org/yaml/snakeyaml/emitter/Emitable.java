package org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.emitter;

import java.io.IOException;
import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.events.Event;

public interface Emitable {
   void emit(Event var1) throws IOException;
}
