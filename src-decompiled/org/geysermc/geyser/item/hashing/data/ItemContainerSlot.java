package org.geysermc.geyser.item.hashing.data;

import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;

public record ItemContainerSlot(int index, ItemStack item) {
}
