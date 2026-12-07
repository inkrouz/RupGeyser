package org.geysermc.geyser.inventory.recipe;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;

public record GeyserStonecutterData(int buttonId, @Nullable ItemStack output) {
}
