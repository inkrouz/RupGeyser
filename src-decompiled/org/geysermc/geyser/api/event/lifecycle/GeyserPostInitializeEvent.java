package org.geysermc.geyser.api.event.lifecycle;

import org.geysermc.event.Event;
import org.geysermc.geyser.api.event.EventBus;
import org.geysermc.geyser.api.event.EventRegistrar;
import org.geysermc.geyser.api.extension.ExtensionManager;

public record GeyserPostInitializeEvent(ExtensionManager extensionManager, EventBus<EventRegistrar> eventBus) implements Event {
}
