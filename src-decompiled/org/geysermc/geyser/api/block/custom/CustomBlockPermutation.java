package org.geysermc.geyser.api.block.custom;

import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;

public record CustomBlockPermutation(CustomBlockComponents components, String condition) {
}
