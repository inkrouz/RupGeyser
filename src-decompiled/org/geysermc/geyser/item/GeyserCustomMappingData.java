package org.geysermc.geyser.item;

import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;

public record GeyserCustomMappingData(CustomItemDefinition definition, ItemDefinition itemDefinition, int integerId) {
}
