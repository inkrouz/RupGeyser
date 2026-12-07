package org.geysermc.geyser.api.util;

import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface MinecraftVersion {
   String versionString();

   int protocolVersion();
}
