package org.geysermc.geyser.api.event.lifecycle;

import java.nio.file.Path;
import java.util.List;
import org.geysermc.event.Event;

@Deprecated
public record GeyserLoadResourcePacksEvent(List<Path> resourcePacks) implements Event {
}
