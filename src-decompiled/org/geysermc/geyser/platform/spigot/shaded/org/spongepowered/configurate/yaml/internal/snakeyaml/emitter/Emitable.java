package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.emitter;

import java.io.IOException;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.events.Event;

public interface Emitable {
   void emit(Event var1) throws IOException;
}
