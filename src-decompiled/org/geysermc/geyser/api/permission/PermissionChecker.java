package org.geysermc.geyser.api.permission;

import org.geysermc.geyser.api.command.CommandSource;
import org.geysermc.geyser.api.util.TriState;

@FunctionalInterface
public interface PermissionChecker {
   TriState hasPermission(CommandSource source, String permission);
}
