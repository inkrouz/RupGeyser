package org.geysermc.geyser.api.event;

import org.geysermc.event.Event;
import org.geysermc.event.subscribe.Subscriber;

public interface ExtensionEventSubscriber<T extends Event> extends Subscriber<T> {
}
