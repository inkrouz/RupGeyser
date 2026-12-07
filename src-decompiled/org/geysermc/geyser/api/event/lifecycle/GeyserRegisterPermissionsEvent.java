package org.geysermc.geyser.api.event.lifecycle;

import org.geysermc.event.Event;
import org.geysermc.geyser.api.util.TriState;

public interface GeyserRegisterPermissionsEvent extends Event {
   void register(String permission, TriState defaultValue);
}
