package org.geysermc.geyser.registry.type;

import org.geysermc.geyser.item.type.Item;

public record NonVanillaItemRegistration(Item javaItem, ItemMapping mapping) {
}
