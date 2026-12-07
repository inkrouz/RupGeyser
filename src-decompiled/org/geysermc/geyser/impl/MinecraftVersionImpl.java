package org.geysermc.geyser.impl;

import org.geysermc.geyser.api.util.MinecraftVersion;

public record MinecraftVersionImpl(String versionString, int protocolVersion) implements MinecraftVersion {
}
