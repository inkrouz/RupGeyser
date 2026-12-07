package org.geysermc.geyser.api.event.lifecycle;

import org.geysermc.event.Event;
import org.geysermc.geyser.api.permission.PermissionChecker;

public interface GeyserRegisterPermissionCheckersEvent extends Event {
   void register(PermissionChecker checker);
}
