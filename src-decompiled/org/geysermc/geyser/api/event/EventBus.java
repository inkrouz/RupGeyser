package org.geysermc.geyser.api.event;

import java.util.Set;
import org.geysermc.event.Event;
import org.geysermc.event.bus.OwnedEventBus;

public interface EventBus<R extends EventRegistrar> extends OwnedEventBus<R, Event, EventSubscriber<R, ? extends Event>> {
   @Override
   <T extends Event> Set<? extends EventSubscriber<R, T>> subscribers(Class<T> eventClass);
}
