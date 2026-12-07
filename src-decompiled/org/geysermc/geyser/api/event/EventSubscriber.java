package org.geysermc.geyser.api.event;

import org.geysermc.event.Event;
import org.geysermc.event.subscribe.OwnedSubscriber;

public interface EventSubscriber<R extends EventRegistrar, T extends Event> extends OwnedSubscriber<R, T> {
}
