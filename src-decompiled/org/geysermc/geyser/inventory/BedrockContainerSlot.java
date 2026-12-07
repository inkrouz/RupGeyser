package org.geysermc.geyser.inventory;

import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;

public record BedrockContainerSlot(ContainerSlotType container, int slot) {
}
