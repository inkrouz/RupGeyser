package org.geysermc.geyser.api.event;

import java.util.Set;
import org.geysermc.event.Event;
import org.geysermc.geyser.api.extension.Extension;

public interface ExtensionEventBus extends org.geysermc.event.bus.EventBus<Event, EventSubscriber<Extension, ? extends Event>> {
   @Override
   <T extends Event> Set<? extends EventSubscriber<EventRegistrar, T>> subscribers(Class<T> eventClass);
}
